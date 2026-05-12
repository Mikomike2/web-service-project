# Push EthioBarberShop to GitHub

## ⚠️ IMPORTANT: Install Git First

You need to install Git before proceeding. Choose one option:

### Option A: Install Git for Windows (Recommended)
1. Download from: https://git-scm.com/download/win
2. Run the installer (use default settings)
3. Restart your terminal/PowerShell
4. Verify installation: `git --version`

### Option B: Install GitHub Desktop (Easier for beginners)
1. Download from: https://desktop.github.com/
2. Install and sign in with your GitHub account
3. Use the GUI to publish your repository

---

## 📋 Steps to Push (After Installing Git)

### Step 1: Open PowerShell in your project folder
```powershell
cd "C:\Users\miki\Desktop\webservice project\Ethiobarbershop-developer-by-next.js-and-springboot"
```

### Step 2: Check current git status
```powershell
git status
```

### Step 3: Check if remote already exists
```powershell
git remote -v
```

### Step 4: Add or update remote repository
If no remote exists:
```powershell
git remote add origin https://github.com/Mikomike2/web-service-project.git
```

If remote already exists (update it):
```powershell
git remote set-url origin https://github.com/Mikomike2/web-service-project.git
```

### Step 5: Ensure you're on main branch
```powershell
git branch -M main
```

### Step 6: Stage all files
```powershell
git add .
```

### Step 7: Check what will be committed
```powershell
git status
```

### Step 8: Commit your changes
```powershell
git commit -m "Initial commit: EthioBarberShop - Full-stack barbershop management system"
```

### Step 9: Push to GitHub
```powershell
git push -u origin main
```

If you get an error about divergent branches, use:
```powershell
git push -u origin main --force
```

---

## 🔐 Authentication

When pushing, GitHub will ask for authentication:

### Option 1: Personal Access Token (Recommended)
1. Go to: https://github.com/settings/tokens
2. Click "Generate new token (classic)"
3. Select scopes: `repo` (full control)
4. Copy the token
5. Use it as your password when Git asks

### Option 2: GitHub CLI
```powershell
# Install GitHub CLI first
winget install --id GitHub.cli

# Authenticate
gh auth login

# Then push normally
git push -u origin main
```

---

## ✅ Verify Success

After pushing, visit:
https://github.com/Mikomike2/web-service-project

You should see all your files there!

---

## 🚨 Troubleshooting

### Error: "Git is not recognized"
- Git is not installed or not in PATH
- Restart your terminal after installing Git
- Or use full path: `"C:\Program Files\Git\bin\git.exe" status`

### Error: "Authentication failed"
- Use a Personal Access Token instead of password
- Or use GitHub Desktop

### Error: "Remote origin already exists"
- Remove it: `git remote remove origin`
- Then add again: `git remote add origin https://github.com/Mikomike2/web-service-project.git`

### Error: "Updates were rejected"
- Force push: `git push -u origin main --force`
- ⚠️ This will overwrite remote repository

---

## 📝 What's Being Pushed

Your repository includes:
- ✅ Backend (Spring Boot + Java)
- ✅ Frontend (Next.js + TypeScript)
- ✅ All service implementations
- ✅ Documentation (README, SYSTEM_OVERVIEW, etc.)
- ❌ node_modules (ignored)
- ❌ .next build files (ignored)
- ❌ target/ compiled files (ignored)
- ❌ .env files (ignored)
- ⚠️ keystore.p12 (now ignored for security)
- ⚠️ application.properties (included - contains DB config)

---

## 🎯 Quick Commands (Copy-Paste After Git Installation)

```powershell
# Navigate to project
cd "C:\Users\miki\Desktop\webservice project\Ethiobarbershop-developer-by-next.js-and-springboot"

# Add remote
git remote add origin https://github.com/Mikomike2/web-service-project.git

# Stage, commit, and push
git add .
git commit -m "Initial commit: EthioBarberShop full-stack application"
git branch -M main
git push -u origin main --force
```

---

## 📞 Need Help?

If you encounter issues:
1. Check the error message carefully
2. Try GitHub Desktop instead (easier)
3. Make sure you're authenticated with GitHub
4. Ensure the repository exists: https://github.com/Mikomike2/web-service-project
