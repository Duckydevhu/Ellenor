package com.example.ellenor // FIGYELEM DIÁKOK: Ezt a sort írjátok át a saját projektetek csomagnevére!

// ==============================================================================
// IMPORTÁLÁSOK (A szerszámosládánk)
// Itt mondjuk meg a Kotlinnak, hogy milyen beépített Androidos eszközöket
// szeretnénk használni. Olyan ez, mintha kipakolnánk a szerszámokat az asztalra
// a munka megkezdése előtt.
// ==============================================================================
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ==============================================================================
// 1. A FŐ AKTIVITÁS (Az alkalmazás belépési pontja)
// ==============================================================================
/*
 * Minden Android appnak van egy "Start" pontja, ez a MainActivity.
 * Amikor a felhasználó rábök az app ikonjára, az operációs rendszer ezt indítja el.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // A setContent mondja meg a telefonnak, hogy mit rajzoljon a képernyőre.
        // Itt kapcsoljuk össze a logikát a Jetpack Compose grafikus motorjával.
        setContent {
            MaterialTheme { // A modern, Google által tervezett dizájn (színek, betűtípusok) betöltése
                Surface(color = MaterialTheme.colorScheme.background) {
                    JelentesApp() // Meghívjuk a mi saját alkalmazás-függvényünket!
                }
            }
        }
    }
}

// ==============================================================================
// 2. AZ ALKALMAZÁS FELÜLETE (UI) ÉS LOGIKÁJA
// ==============================================================================
/*
 * A @Composable annotáció (címke) azt jelenti, hogy ez a függvény képes
 * felhasználói felületet (gombokat, szövegeket) "rajzolni" a képernyőre.
 */
@Composable
fun JelentesApp() {
    // A Context az Androidban olyan, mint egy útlevél. Ha a rendszerhez akarunk
    // nyúlni (pl. fájlt menteni, vagy felugró üzenetet mutatni), szükségünk van rá.
    val context = LocalContext.current

    // --- AZ ÁLLAPOTOK (STATE) / APP MEMÓRIÁJA ---
    // A 'remember' és 'mutableStateOf' páros nagyon fontos a Compose-ban!
    // Ezek olyan memóriafiókok, amiket a grafikus motor figyel.
    // Ha a tartalmuk megváltozik (pl. a felhasználó gépel valamit), a képernyő
    // AZONNAL és automatikusan újrarajzolja magát az új adatokkal.
    var leiras by remember { mutableStateOf("") }
    var kepek by remember { mutableStateOf(listOf<Bitmap>()) }

    // --- KAMERA INDÍTÓ (Kisképet ad vissza) ---
    // Androidon nem mi írjuk meg a kamerát. Helyette "megkérjük" az operációs
    // rendszert, hogy nyissa meg a telefon saját kameráját, és adja vissza a fotót.
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        // Ha sikeresen fotózott, és még nincs 10 képünk, betesszük a listába.
        if (bitmap != null && kepek.size < 10) {
            kepek = kepek + bitmap
        }
    }

    // --- GALÉRIA INDÍTÓ (Több kép kiválasztása) ---
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        // Kiszámoljuk, mennyi helyünk van még a maximum 10-ig.
        val maradekHely = 10 - kepek.size
        // Csak annyi képet engedünk feldolgozni, amennyi helyünk van.
        val feldolgozandoUris = uris.take(maradekHely)

        // A kiválasztott képek útvonalait (URI) valódi, tömörített képekké (Bitmap) alakítjuk.
        val ujBitmapek = feldolgozandoUris.mapNotNull { uri ->
            loadAndCompressBitmap(context, uri)
        }
        kepek = kepek + ujBitmapek // Hozzáadjuk a meglévőkhöz
    }

    // --- A KÉPERNYŐ FELÉPÍTÉSE (GRAFIKA) ---
    // A Column egy függőleges oszlop. Fentről lefelé pakolja az elemeket.
    Column(
        modifier = Modifier
            .fillMaxSize() // Foglalja el az egész képernyőt
            .padding(16.dp) // Legyen 16 pixel (dp) margó a széleken
    ) {
        // Főcím
        Text("Terepi Jelentés Készítő", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp)) // Üres hely (térköz)

        // 1. SZÖVEGES LEÍRÁS (Multiline bevitel)
        OutlinedTextField(
            value = leiras, // Az érték a memóriafiókunkból jön
            onValueChange = { leiras = it }, // Ha gépelünk, frissül a memóriafiók (it = a beírt szöveg)
            label = { Text("Munkavégzés leírása, megjegyzések...") },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f), // A weight(1f) miatt ez a mező kinyúlik, és kitölti a szabad helyet!
            singleLine = false, // Engedjük a többsoros (multiline) gépelést
            maxLines = Int.MAX_VALUE // Bármennyi sort elbír
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Fotók számlálója (A ${...} szintaxissal változókat tehetünk a szövegbe)
        Text("Csatolt fotók: ${kepek.size} / 10", style = MaterialTheme.typography.titleMedium)

        // GOMBOK SORBAN: A Row vízszintesen egymás mellé pakolja az elemeket
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp) // A gombok közötti távolság
        ) {
            Button(
                onClick = { cameraLauncher.launch() }, // Rábökéskor indítja a kamerát
                enabled = kepek.size < 10, // Ha elértük a 10-et, a gomb inaktív lesz (kiszürkül)
                modifier = Modifier.weight(1f) // 50-50%-ban osztoznak a helyen a másik gombbal
            ) {
                Text("📷 Kamera")
            }
            OutlinedButton(
                onClick = { galleryLauncher.launch("image/*") }, // "image/*" = csak képeket mutasson
                enabled = kepek.size < 10,
                modifier = Modifier.weight(1f)
            ) {
                Text("🖼 Galéria")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // KÉPEK ELŐNÉZETI RÁCSA (Galéria)
        // A LazyVerticalGrid egy nagyon okos (Lazy = Lusta) lista. Csak azokat a képeket
        // tölti be a memóriába, amik épp látszanak a képernyőn, így spórol a telefon erejével.
        LazyVerticalGrid(
            columns = GridCells.Adaptive(80.dp), // A képek kb 80dp szélesek legyenek, a gép kiszámolja hány fér egymás mellé
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp), // A rács fixen csak a képernyő egy kis részét foglalja el
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Végigmegyünk a 'kepek' listán, és minden képet (bmp) kirajzolunk
            items(kepek) { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(), // A nyers adatot képernyőn megjeleníthető formátummá alakítjuk
                    contentDescription = "Fotó",
                    modifier = Modifier
                        .aspectRatio(1f) // Legyen tökéletes négyzet alakú az előnézet
                        .background(Color.LightGray),
                    contentScale = ContentScale.Crop // Ha nem négyzet alakú a fotó, levágja a széleit az előnézetben
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ALSÓ GOMBSOR: Új űrlap ÉS Küldés
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ÚJ GOMB (Törlés)
            OutlinedButton(
                onClick = {
                    // Egyszerűen kiürítjük a memóriafiókokat, és a képernyő azonnal reagál rá!
                    leiras = ""
                    kepek = emptyList()
                    Toast.makeText(context, "Űrlap törölve!", Toast.LENGTH_SHORT).show() // Felugró buborék
                },
                modifier = Modifier.weight(0.3f), // Kisebb helyet foglal, mint a mentés
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
            ) {
                Text("Új")
            }

            // KÜLDÉS GOMB (PDF Generálás)
            Button(
                onClick = {
                    // Biztonsági ellenőrzés: Ne küldjünk üres fájlt!
                    if (leiras.isBlank() && kepek.isEmpty()) {
                        Toast.makeText(context, "Üres jelentést nem lehet küldeni!", Toast.LENGTH_SHORT).show()
                    } else {
                        // Meghívjuk a saját PDF készítő függvényünket
                        val pdfFile = createPdf(context, leiras, kepek)
                        if (pdfFile != null) {
                            // Ha sikerült a PDF generálás, átadjuk az email kliensnek
                            sharePdfViaEmail(context, pdfFile)
                        } else {
                            Toast.makeText(context, "Hiba a PDF generálásakor!", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.weight(0.7f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("📧 Küldés")
            }
        }
    }
}

// ==============================================================================
// 3. SEGÉDFÜGGVÉNYEK (A "Gépház")
// Ezek a függvények nem rajzolnak a képernyőre, ők a háttérben végzik a piszkos munkát.
// ==============================================================================

/*
 * KÉP TÖMÖRÍTŐ: A mai telefonok 20-50 Megapixeles képeket lőnek. Ha ezeket
 * nyersen betennénk a PDF-be, az egy 100 MB-os fájl lenne, ami nem megy el emailben.
 * Ez a függvény betölti a képet, és lekicsinyíti maximum 800 pixelre.
 */
fun loadAndCompressBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        // 1. Kép betöltése a galéria útvonaláról (A verziótól függően kétféleképpen)
        val originalBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }

        // 2. Tömörítés matematikája (Arányok megtartásával kicsinyítünk)
        val maxU = 800f
        val ar = originalBitmap.width.toFloat() / originalBitmap.height.toFloat() // Képarány
        var w = maxU
        var h = maxU
        if (ar > 1) h = w / ar else w = h * ar // Kiszámoljuk az új szélességet és magasságot

        // 3. Létrehozzuk és visszaadjuk a kicsinyített verziót
        Bitmap.createScaledBitmap(originalBitmap, w.toInt(), h.toInt(), true)
    } catch (e: Exception) {
        e.printStackTrace() // Ha hiba van (pl. hibás fájl), a program nem omlik össze, csak null-t ad
        null
    }
}

/*
 * PDF GENERÁLÓ MOTOR
 * Itt olyan, mintha egy láthatatlan rajzlapra (Canvas) írnánk a kóddal.
 */
fun createPdf(context: Context, text: String, images: List<Bitmap>): File? {
    val document = PdfDocument() // Új PDF dokumentum indítása
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Standard A4 lap mérete pontokban (pt)
    var page = document.startPage(pageInfo)
    var canvas = page.canvas // A Canvas az a "vászon", amire rajzolni tudunk

    // --- 1. SZÖVEG BEÁLLÍTÁSA ---
    // Az ékezetek (ő, ű) helyes megjelenítéséhez bekapcsoljuk az élsimítást (ANTI_ALIAS_FLAG)
    // és utasítjuk, hogy a rendszer modern betűtípusát használja.
    val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        textSize = 14f
        typeface = Typeface.DEFAULT
    }

    // A StaticLayout egy nagyon okos eszköz: automatikusan tördeli a szöveget
    // a sorok végén, így az nem fog "lelógni" a papírról.
    val textWidth = 515 // A papír szélessége (595) mínusz a kétoldali margó
    val staticLayout = StaticLayout.Builder.obtain(text, 0, text.length, textPaint, textWidth)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .build()

    // Szöveg rárajzolása a vászonra
    canvas.save()
    canvas.translate(40f, 40f) // X, Y koordináták: Balra 40pt, Fentre 40pt margó
    staticLayout.draw(canvas)
    canvas.restore()

    // Megjegyezzük, hol tartunk a papíron függőlegesen (Y tengely)
    var currentY = 40f + staticLayout.height + 20f

    // --- 2. KÉPEK KIRAJZOLÁSA ---
    for (img in images) {
        val imgWidth = 400f
        val scale = imgWidth / img.width
        val imgHeight = img.height * scale

        // Ha a következő kép már nem férne ki a lap alján (túllóg a 800-as határon)
        if (currentY + imgHeight > 800f) {
            document.finishPage(page) // Lezárjuk a jelenlegi oldalt
            page = document.startPage(pageInfo) // Nyitunk egy vadonatúj üres oldalt
            canvas = page.canvas
            currentY = 40f // Visszaugrunk a lap tetejére
        }

        // Kép átméretezése a PDF-hez, és kirajzolása
        val scaledForPdf = Bitmap.createScaledBitmap(img, imgWidth.toInt(), imgHeight.toInt(), true)
        canvas.drawBitmap(scaledForPdf, 40f, currentY, Paint())
        currentY += imgHeight + 20f // Lefelé lépünk a következő képhez
    }

    document.finishPage(page) // Lezárjuk a legutolsó oldalt

    // --- 3. FÁJL MENTÉSE ÉS ELNEVEZÉSE ---
    // DINAMIKUS FÁJLNÉV: Az aktuális dátumból és időből generálunk nevet,
    // így sosem írják felül egymást a fájlok. pl.: terepi_jelentes_2405031430.pdf
    val dateFormat = SimpleDateFormat("yyMMddHHmm", Locale.getDefault())
    val dateString = dateFormat.format(Date())
    val fileName = "terepi_jelentes_$dateString.pdf"

    // A Cache (Gyorsítótár) mappába mentünk. Ezt az Android automatikusan
    // törli majd később, ha betelik a telefon, így az appunk nem foglal felesleges helyet.
    val file = File(context.cacheDir, fileName)
    return try {
        document.writeTo(FileOutputStream(file)) // Adatok kiírása a fizikai fájlba
        document.close()
        file
    } catch (e: Exception) {
        e.printStackTrace()
        document.close()
        null
    }
}

/*
 * EMAIL KÜLDŐ MOTOR (Az Intent-ek mágiája)
 * Az Android biztonságos rendszer. Egyik app (a miénk) nem nyúlhat bele csak úgy egy másikba (Gmail).
 * Ehelyett egy üzenetet ("Intent"-et, azaz Szándékot) küldünk a rendszernek, hogy van
 * egy fájlunk, amit el akarunk küldeni, és a rendszer felajánlja a megfelelő appokat.
 */
fun sharePdfViaEmail(context: Context, pdfFile: File) {
    // Biztonsági megosztás: Generálunk egy speciális hivatkozást (URI) a fájlhoz.
    // (Ehhez kell a FileProvider beállítás az AndroidManifest.xml fájlban!)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", pdfFile)

    // Létrehozzuk az üzenetet (Szándékot) az ACTION_SEND paranccsal
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf" // Megmondjuk, hogy ez egy PDF
        putExtra(Intent.EXTRA_STREAM, uri) // Becsatoljuk a fájlt
        putExtra(Intent.EXTRA_SUBJECT, "${pdfFile.name}") // Email tárgya (A dinamikus fájlnév)
        putExtra(Intent.EXTRA_TEXT, "Tisztelt Címzett!\n\nMellékelve küldöm a jelentést és a fotókat PDF formátumban.") // Alapértelmezett email szöveg
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // Ideiglenes engedélyt adunk a Gmail-nek, hogy elolvashassa a fájlt a mi mappánkból
    }

    // Elindítjuk az Android "Mivel nyissam meg?" (Chooser) választóképernyőjét.
    context.startActivity(Intent.createChooser(intent, "Küldés emailben..."))
}