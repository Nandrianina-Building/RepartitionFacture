# Répartition Facture – application Android native

Kotlin · Jetpack Compose · Room · BigDecimal · PdfDocument. 100 % hors ligne (aucune permission INTERNET).

## Obtenir l'APK (≈ 5 min)
1. Installer Android Studio (Koala ou plus récent) et l'ouvrir : **File > Open** > dossier `RepartitionFacture`.
2. Attendre la synchronisation Gradle (téléchargement automatique du SDK 34 et des bibliothèques ; Internet requis une seule fois).
3. **Build > Build APK(s)** (ou `Build > Generate Signed App Bundle / APK`).
4. L'APK se trouve dans `app/build/outputs/apk/debug/app-debug.apk`. Copiez-le sur le téléphone et installez-le
   (autoriser « sources inconnues »).

Sans PC : mettre ce dossier sur GitHub ; le workflow `.github/workflows/build-apk.yml` compile l'APK (onglet Actions > Artifacts).

## Tests
`./gradlew test` (ou clic droit sur `CalculatorTest`) : vérifie l'exemple Mino 13 / Rija 4 → 77 000 Ar / 24 100 Ar.

## Structure
- `data/Db.kt` : Room (factures, personnes, historique indépendant par copie).
- `logic/` : `Calculator` (BigDecimal, arrondi exact à la centaine supérieure), `Money` (validation, format « 77 000 Ar »).
- `pdf/` : `InvoicePdf` (A4, grille, pointillés de découpe, compact/standard), `CsvExport`, `PdfActions` (partage, impression, aperçu).
- `ui/` : 6 écrans (Accueil, Répartition, Résultats, Factures PDF, Historique, Paramètres).
