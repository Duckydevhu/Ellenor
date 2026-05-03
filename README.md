# 📱 Terepi Jelentés Készítő (Field Report App)
**Oktatási Példaprojekt Android Fejlesztéshez (Kotlin & Jetpack Compose)**

Üdvözöllek ebben a példaprojektben! Ez az alkalmazás azt a valós ipari problémát oldja meg, amikor a terepen lévő kollégáknak (pl. gépellenőrök, építésvezetők) gyorsan kell szöveges és fotós dokumentációt készíteniük, majd azt egy hivatalos PDF formátumban azonnal továbbítani a központba.

A kód szándékosan egyetlen fő fájlban (`MainActivity.kt`) van tartva, bőséges magyar nyelvű kommentekkel ellátva, hogy lépésről lépésre megérthesd a modern Android fejlesztés alapjait.

---

## ✨ Főbb funkciók
* 📝 **Multiline Szövegbevitel:** Görgethető szövegdoboz korlátlan karakterszámmal.
* 📷 **Kamera és Galéria Integráció:** Akár 10 db fotó csatolása a telefon kamerájával vagy a galériából.
* 🗜️ **Képoptimalizálás:** A memóriatakarékosság érdekében a betöltött fotók automatikusan átméretezésre kerülnek.
* 📄 **Dinamikus PDF Generálás:** A szövegből és a képekből egy megosztásra kész, A4-es méretű PDF készül a háttérben.
* 📧 **Azonnali Megosztás:** Az app közvetlenül átadja a PDF-et a telefon alapértelmezett levelezőjének (pl. Gmail), kitöltve a tárgyat és az üzenet törzsét.

---

## 🧠 Mit fogsz tanulni ebből a kódból?
Ha áttanulmányozod a projektet, a következő technológiákat fogod megérteni:
1.  **Jetpack Compose:** A Google legújabb, modern felületépítő keretrendszere (nincs több XML layout!).
2.  **State (Állapot) Kezelés:** Hogyan reagál a felület azonnal a memóriában lévő változók (`remember`, `mutableStateOf`) változására.
3.  **Activity Result API:** A modern módszer a kamera és a galéria meghívására (jogosultságkérések nélkül, biztonságosan).
4.  **PdfDocument & Canvas:** Alacsony szintű "rajzolás" kóddal – szövegtördelés és képek elhelyezése egy virtuális papírlapon.
5.  **FileProvider & Intents:** Hogyan oszthatunk meg biztonságosan egy általunk generált fájlt egy másik alkalmazással (pl. levelező).

---

## 🚀 Telepítés és Futtatás (Getting Started)

### 1. Előkészületek
* Győződj meg róla, hogy a gépeden telepítve van az **Android Studio** legfrissebb verziója.
* Szükséged lesz egy **Emulátorra** (virtuális telefonra) vagy egy kábellel csatlakoztatott **valós Android készülékre**.

### 2. A projekt letöltése (Klónozás)
1. Nyisd meg az Android Studiót.
2. A kezdőképernyőn válaszd a **Get from VCS** (vagy `File > New > Project from Version Control...`) opciót.
3. Másold be ennek a GitHub repónak a linkjét a URL mezőbe.
4. Kattints a **Clone** gombra.

### 3. Futtatás
Amikor a projekt megnyílik, az Android Studio elkezdi letölteni a szükséges komponenseket (ezt alul egy töltőcsík jelzi). **Várd meg, amíg a "Gradle Sync" befejeződik!**
Ezután válaszd ki a telefonodat a felső menüsorban, és kattints a zöld **Play (▶)** gombra.

---

## 📂 Hol találod a kódot? (Navigáció)
Nem kell elveszned a rengeteg fájl között. A lényeget itt találod:

* 🧠 **A teljes logika és UI:** `app/src/main/java/com/example/ellenor/MainActivity.kt` *(Itt kezdd az olvasást!)*
* 🔐 **A fájlmegosztási engedélyek:**
    * `app/src/main/AndroidManifest.xml` *(Itt van regisztrálva a FileProvider)*
    * `app/src/main/res/xml/file_paths.xml` *(Itt engedélyezzük a cache mappa megosztását)*

---

## ⚠️ Fontos tippek a teszteléshez (Diákoknak!)

1.  **"Nem tudok ékezetet gépelni!"**
    * *Magyarázat:* A virtuális telefon (Emulátor) alapból angol billentyűzettel indul.
    * *Megoldás:* Teszteléskor tartsd lenyomva hosszan az egeret az `a` betűn az `á` eléréséhez, VAGY a virtuális telefon beállításaiban (Settings > System > Languages) add hozzá a magyar nyelvet.
2.  **"A Küldés gombra nyomva nem történik semmi / Nem jön fel a Gmail!"**
    * *Magyarázat:* Az emulátorokon gyakran nincs feltelepítve semmilyen levelező program, így az Android nem tudja kinek átadni a PDF-et.
    * *Megoldás:* **Ezt a funkciót a saját, igazi telefonodon teszteld!** Generálj egy APK-t (`Build > Build Bundle(s) / APK(s) > Build APK(s)`), küldd át magadnak, és telepítsd fel!

---
*Készült oktatási céllal. Jó kódolást és sikeres felfedezést! 👨‍💻👩‍💻*
