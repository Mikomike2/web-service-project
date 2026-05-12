package com.barbershop.modules.image.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.barbershop.modules.barber.model.entity.Barber;
import com.barbershop.modules.barber.repository.BarberRepository;
import com.barbershop.modules.customer.model.entity.Customer;
import com.barbershop.modules.customer.repository.CustomerRepository;
import com.barbershop.modules.image.model.entity.Image;
import com.barbershop.modules.image.repository.ImageRepository;
import com.barbershop.modules.owner.model.entity.Owner;
import com.barbershop.modules.owner.repository.OwnerRepository;
import com.barbershop.modules.shared.exception.ResourceNotFoundException;
import com.barbershop.modules.shop.model.entity.Shop;
import com.barbershop.modules.shop.repository.ShopRepository;

@Service
@Transactional
public class ImageServiceImpl implements ImageService {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    private final ImageRepository imageRepository;
    private final OwnerRepository ownerRepository;
    private final BarberRepository barberRepository;
    private final CustomerRepository customerRepository;
    private final ShopRepository shopRepository;

    public ImageServiceImpl(ImageRepository imageRepository, OwnerRepository ownerRepository,
            BarberRepository barberRepository, CustomerRepository customerRepository,
            ShopRepository shopRepository) {
        this.imageRepository = imageRepository;
        this.ownerRepository = ownerRepository;
        this.barberRepository = barberRepository;
        this.customerRepository = customerRepository;
        this.shopRepository = shopRepository;
    }

    @Override
    public Image uploadForOwner(Long ownerId, MultipartFile file) throws IOException {
        Owner owner = ownerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
        imageRepository.findByOwnerId(ownerId).ifPresent(img -> {
            deleteFileFromDisk(img.getFileName());
            imageRepository.delete(img);
        });
        Image image = saveFile(file);
        image.setOwner(owner);
        return imageRepository.save(image);
    }

    @Override
    @Transactional(readOnly = true)
    public Image getOwnerImage(Long ownerId) {
        return imageRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found for owner: " + ownerId));
    }

    @Override
    public void deleteOwnerImage(Long ownerId) {
        imageRepository.findByOwnerId(ownerId).ifPresent(img -> {
            deleteFileFromDisk(img.getFileName());
            imageRepository.delete(img);
        });
    }

    @Override
    public Image updateOwnerImage(Long ownerId, MultipartFile file) throws IOException {
        return uploadForOwner(ownerId, file);
    }

    @Override
    public Image uploadForBarber(Long barberId, MultipartFile file) throws IOException {
        Barber barber = barberRepository.findById(barberId)
                .orElseThrow(() -> new ResourceNotFoundException("Barber not found: " + barberId));
        imageRepository.findByBarberId(barberId).ifPresent(img -> {
            deleteFileFromDisk(img.getFileName());
            imageRepository.delete(img);
        });
        Image image = saveFile(file);
        image.setBarber(barber);
        return imageRepository.save(image);
    }

    @Override
    public Image uploadForCustomer(Long customerId, MultipartFile file) throws IOException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));
        imageRepository.findByCustomerId(customerId).ifPresent(img -> {
            deleteFileFromDisk(img.getFileName());
            imageRepository.delete(img);
        });
        Image image = saveFile(file);
        image.setCustomer(customer);
        return imageRepository.save(image);
    }

    @Override
    public Image uploadForShop(Long shopId, MultipartFile file) throws IOException {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found: " + shopId));
        imageRepository.findByShopId(shopId).ifPresent(img -> {
            deleteFileFromDisk(img.getFileName());
            imageRepository.delete(img);
        });
        Image image = saveFile(file);
        image.setShop(shop);
        return imageRepository.save(image);
    }

    @Override
    public Resource loadFileAsResource(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
        Resource resource = new UrlResource(filePath.toUri());
        if (resource.exists()) return resource;
        throw new ResourceNotFoundException("File not found: " + fileName);
    }

    @Override
    public void deleteFileFromDisk(String fileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {
        }
    }

    private Image saveFile(MultipartFile file) throws IOException {
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path uploadPath = Paths.get(uploadDir);
        Files.createDirectories(uploadPath);
        Path targetPath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        return new Image(fileName, file.getOriginalFilename(), file.getContentType(),
                file.getSize(), targetPath.toString(), "/api/images/files/" + fileName);
    }
}
