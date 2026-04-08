# 📱 Smart Expense Manager — Guide Complet du Projet

---

## 1. 🧠 ARCHITECTURE DU PROJET

### Activités (3 activités)

| Activité | Rôle |
|---|---|
| **MainActivity** | Écran principal : liste des dépenses (ListView), filtre par catégorie (Spinner), affichage du total, vérification du budget, suppression par clic long |
| **AddExpenseActivity** | Formulaire : ajout d'une nouvelle dépense OU modification d'une existante (mode détecté via Intent extra) |
| **StatsActivity** | Statistiques : total général, nombre de dépenses, répartition par catégorie avec pourcentages |

### Flux de navigation

```
MainActivity
  ├── Menu "Ajouter" ──→ AddExpenseActivity (mode création)
  ├── Clic sur un item ──→ AddExpenseActivity (mode édition, via expense_id)
  ├── Menu "Statistiques" ──→ StatsActivity
  └── Menu "Définir budget" ──→ AlertDialog (saisie du montant)
```

### Classes utilitaires

| Classe | Rôle |
|---|---|
| **Expense.java** | Modèle Realm — représente une dépense en base de données |
| **ExpenseAdapter.java** | Adapter personnalisé (BaseAdapter) pour le ListView |
| **MyApplication.java** | Initialisation de Realm au démarrage de l'app |

---

## 2. 📁 STRUCTURE DES FICHIERS

```
app/src/main/
├── AndroidManifest.xml
├── java/com/example/smartexpensemanager/
│   ├── activities/
│   │   ├── MainActivity.java          ← Liste + filtre + budget
│   │   ├── AddExpenseActivity.java    ← Formulaire ajout/modif
│   │   └── StatsActivity.java         ← Statistiques
│   ├── adapters/
│   │   └── ExpenseAdapter.java        ← Adapter personnalisé
│   ├── models/
│   │   └── Expense.java               ← Modèle Realm
│   └── utils/
│       └── MyApplication.java         ← Init Realm
├── res/
│   ├── layout/
│   │   ├── activity_main.xml          ← ConstraintLayout
│   │   ├── activity_add_expense.xml   ← LinearLayout (formulaire)
│   │   ├── activity_stats.xml         ← LinearLayout (stats)
│   │   └── item_expense.xml           ← Ligne ListView
│   ├── menu/
│   │   └── menu_main.xml             ← 3 actions
│   └── values/
│       ├── strings.xml
│       ├── colors.xml
│       └── themes.xml
```

---

## 3. 🧱 DESCRIPTION DE CHAQUE FICHIER

### Java

- **MyApplication.java** : Classe Application personnalisée. Initialise Realm avec `Realm.init()` et configure le schéma. Déclarée dans le Manifest via `android:name`.

- **Expense.java** : Modèle de données qui étend `RealmObject`. Champs : id (UUID, clé primaire), amount, category, description, date, timestamp. Permet le stockage automatique dans Realm.

- **ExpenseAdapter.java** : Hérite de `BaseAdapter`. Implémente le pattern ViewHolder pour optimiser le scroll. Affiche catégorie, description, date et montant. Applique une couleur dynamique par catégorie via une barre latérale colorée.

- **MainActivity.java** : Activité principale. Charge les dépenses depuis Realm, les affiche dans un ListView via l'adapter personnalisé. Gère le filtrage par catégorie (Spinner), calcule le total, vérifie le budget, et permet la suppression via clic long avec confirmation AlertDialog. Le menu donne accès à l'ajout, aux stats et à la définition du budget.

- **AddExpenseActivity.java** : Formulaire avec EditText (montant, description), Spinner (catégorie) et DatePickerDialog. Fonctionne en deux modes : création (par défaut) ou édition (si un `expense_id` est passé via Intent). Valide tous les inputs avant la sauvegarde Realm.

- **StatsActivity.java** : Troisième activité requise. Lit toutes les dépenses depuis Realm, calcule le total et le nombre, puis affiche la répartition par catégorie avec montant et pourcentage dans un ListView (SimpleAdapter).

### Layouts XML

- **activity_main.xml** : ConstraintLayout avec titre, info budget, Spinner de filtre, total, et ListView.
- **activity_add_expense.xml** : LinearLayout vertical avec les champs du formulaire.
- **activity_stats.xml** : LinearLayout vertical avec les stats et un ListView.
- **item_expense.xml** : LinearLayout horizontal = barre couleur + infos texte + montant.

### Menu XML

- **menu_main.xml** : 3 items — Ajouter (icône dans la barre), Statistiques (overflow), Définir budget (overflow).

---

## 4. 🧪 LOGIQUE MÉTIER

### Calcul du total
Dans `MainActivity.loadExpenses()`, on itère sur les résultats Realm et on additionne les montants :
```java
double total = 0;
for (Expense e : list) { total += e.getAmount(); }
```

### Gestion du budget
- Le budget est saisi via un AlertDialog (menu "Définir budget")
- `checkBudget(total)` compare le total au budget :
  - Budget non défini → texte gris
  - Budget respecté → texte vert avec le restant
  - Budget dépassé → texte rouge + Toast d'alerte

### Filtrage par catégorie
- Le Spinner contient "Toutes" + les 6 catégories
- À chaque sélection, `loadExpenses()` filtre avec `realm.where(Expense.class).equalTo("category", cat)`

### Tri par date
- Les résultats sont triés par `timestamp` décroissant (plus récent en premier) via `.sort("timestamp", Sort.DESCENDING)`

### Couleurs par catégorie
- L'adapter utilise une HashMap statique qui associe chaque catégorie à une couleur hex
- La barre latérale `viewCategoryColor` prend cette couleur

---

## 5. 📚 CONCEPTS TP COUVERTS (Checklist)

| Concept | Où dans le code |
|---|---|
| ConstraintLayout | `activity_main.xml` |
| LinearLayout | `activity_add_expense.xml`, `item_expense.xml` |
| EditText, Button, TextView | Tous les layouts |
| Intent + navigation | `MainActivity` → `AddExpenseActivity` / `StatsActivity` |
| Intent extras | `expense_id` passé pour le mode édition |
| 3 activités minimum | MainActivity, AddExpenseActivity, StatsActivity |
| Menu XML | `res/menu/menu_main.xml` |
| `onOptionsItemSelected` | `MainActivity.java` |
| Toast | Suppression, budget, sauvegarde |
| ListView | `MainActivity`, `StatsActivity` |
| Adapter personnalisé (BaseAdapter) | `ExpenseAdapter.java` avec ViewHolder |
| Realm (Create) | `AddExpenseActivity.saveExpense()` |
| Realm (Read) | `MainActivity.loadExpenses()`, `StatsActivity.loadStats()` |
| Realm (Update) | `AddExpenseActivity` en mode édition |
| Realm (Delete) | `MainActivity.deleteExpense()` |
| Validation des inputs | `AddExpenseActivity.saveExpense()` |
| Gestion des clics | `onItemClickListener`, `onItemLongClickListener`, `onClick` |
| Calcul logique | Total, budget, pourcentages |

---

## 6. 🚀 MISE EN ROUTE

### Étape 1 : Créer le projet
1. Ouvrir Android Studio → New Project → Empty Activity
2. Nom : `SmartExpenseManager`
3. Package : `com.example.smartexpensemanager`
4. Langage : **Java**
5. Min SDK : API 24

### Étape 2 : Configurer Realm
Dans `build.gradle` (Project) ajouter dans `dependencies` du `buildscript` :
```groovy
classpath 'io.realm:realm-gradle-plugin:10.18.0'
```

Dans `build.gradle` (App) ajouter en haut :
```groovy
apply plugin: 'realm-android'
```

Et le bloc :
```groovy
realm { syncEnabled = false }
```

### Étape 3 : Copier les fichiers
Copier chaque fichier Java et XML dans les bons dossiers selon la structure ci-dessus.

### Étape 4 : Sync Gradle + Run
- File → Sync Project with Gradle Files
- Run sur émulateur ou appareil physique

---

## 7. 🎯 CONSEILS POUR LA SOUTENANCE

- **Montrer le CRUD** : Ajouter, voir, modifier (clic court), supprimer (clic long)
- **Montrer le filtre** : Changer la catégorie dans le Spinner
- **Montrer le budget** : Définir un budget, ajouter des dépenses jusqu'au dépassement → montrer l'alerte
- **Montrer les stats** : Naviguer vers StatsActivity pour la répartition
- **Expliquer le code** : Insister sur Realm, l'Adapter personnalisé, les Intents
- **Mentionner les bonnes pratiques** : ViewHolder, validation, séparation des responsabilités

Bonne soutenance ! 🎓
