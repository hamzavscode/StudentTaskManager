# 📚 StudentTaskManager

**StudentTaskManager** est une application Android native développée en **Kotlin**.  
Elle est conçue pour aider les étudiants à organiser leurs tâches académiques, gérer leurs révisions et ne plus jamais rater d’échéances grâce à un système de rappels intelligent et multimédia.

---

## 🚀 Fonctionnalités Principales

### 📝 Gestion complète des tâches (CRUD)
- Création, modification et suppression de tâches
- Champs : titre, description détaillée, date d’échéance

### 🖼️ Support multimédia
- Ajout de photos via **Caméra** ou **Galerie**
- Sauvegarde de notes de cours, tableaux ou documents visuels

### ⏰ Système de rappels automatisés
- Notifications en temps réel avant chaque échéance

### 🌙 Mise à jour du soir
- Notification récapitulative quotidienne à **22h**
- Liste des tâches prévues pour le lendemain

### 🔍 Organisation & recherche
- Recherche textuelle instantanée
- Filtrage par statut :
  - Toutes
  - En cours
  - Terminées

### 📜 Historique des notifications
- Journal consultable de tous les rappels reçus

### 🧹 Maintenance automatique
- Nettoyage des tâches terminées datant de plus de **30 jours**
- Optimisation de l’espace de stockage

---

## 🛠️ Stack Technique

- **Langage** : Kotlin  
- **Interface utilisateur** : XML + Material Design 3  
  - CardView  
  - FloatingActionButton  
  - TextInputLayout  
- **Traitement en arrière-plan** : WorkManager  
- **Stockage local** : SharedPreferences + Gson  
- **Permissions** : EasyPermissions  
  - Caméra  
  - Stockage  
  - Notifications  

---

## 📋 Prérequis

Avant de lancer le projet, assurez-vous d’avoir :

- Android Studio **Ladybug** ou version plus récente
- **JDK 17** ou supérieur
- Un appareil Android physique ou un émulateur  
  - **API 26 minimum recommandée**

---

## ⚙️ Installation

1. Cloner ou extraire le projet dans votre répertoire local  
2. Ouvrir **Android Studio**  
3. Cliquer sur **Open** et sélectionner le dossier racine `StudentTaskManager`  
4. Attendre la fin de la synchronisation **Gradle**

---

## ▶️ Exécution

1. Connecter un appareil Android via USB (débogage USB activé)  
   **ou** lancer un émulateur  
2. Cliquer sur le bouton **Run ▶️** dans Android Studio

---

## 🧪 Tests

### ✅ Tests unitaires

### 🧪 Tests UI (Espresso)

---

## 📂 Structure du Projet

- `ui/` : Activités (Main, Add, Edit, NotificationHistory)  
- `adapter/` : Gestion des listes (RecyclerView)  
- `worker/` : Tâches en arrière-plan  
  - Reminder  
  - Sync  
  - Cleanup  
- `storage/` : Persistance des données  
- `notification/` : Création des canaux et envoi des notifications  

---

## 👨‍💻 Auteur

Développé par **Hamza JOUAL & Zakaria DIOURI**  
🎓 Projet académique Android
