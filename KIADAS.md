# Argabor Hacker’s Keyboard – kiadási útmutató

Az új alkalmazás azonosítója `io.github.argabor.hackerskeyboard`, az [eredeti Hacker’s Keyboard](https://github.com/klausw/hackerskeyboard) azonosítója `org.pocketworkstation.pckeyboard`. A két alkalmazás egymás mellett telepíthető; az új változat nem frissíti az eredetit. A debug és a release változat viszont azonos csomagnevű, ezért eltérő aláírás esetén a debug változatot előbb el kell távolítani.

**Aktuális kiadás: `v1.42.0-beta.1`, kizárólag tesztelésre.** Hivatalos tároló: [argabor/hackerskeyboard](https://github.com/argabor/hackerskeyboard).

## Áttérés a debug változatról

1. Az Android beállításaiban válts a telefon gyári billentyűzetére, és ellenőrizd, hogy tudsz vele írni.
2. Távolítsd el a debug változatot. **Ez törli a beállításait.**
3. Telepítsd a bétát, engedélyezd, majd állítsd be újra.

Ebben a változatban nincs gyorsváltó másik billentyűzetre. A váltáshoz az Android saját beállításait használd.

## 1. Kiadás előtti ellenőrzés

- Növeld az `app/build.gradle` fájlban a `versionCode` értékét, és aktualizáld a `versionName` mezőt.
- Teszteld a telepítést, a billentyűzet engedélyezését, a magyar kiosztást és a frissítést.
- Az [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) szerint mellékeld a licencet, őrizd meg az eredeti szerzői jogi és alkalmazandó `NOTICE` közleményeket. Minden módosított fájlban jól láthatóan jelezd a módosítást.
- Ellenőrizd, hogy a VoiceIME Java-forrásból fordul, és a régi `app/libs/voiceimeutils.jar` nincs a projektben. A forrás a [google-voice-typing-integration](https://github.com/ahmadkhan1/google-voice-typing-integration/tree/5763e36eab3167fdd15f9ff4cb86a7777cc74226) tárolóból származik, az F-Droid által is használt, rögzített `5763e36eab3167fdd15f9ff4cb86a7777cc74226` commitból. Őrizd meg az Apache 2.0 fejléceket, és jelöld a helyi módosításokat.
- Ellenőrizd, hogy új telepítéskor a hangbevitel ki van kapcsolva, és a külön beszédfelismerő ablakot megnyitó tartalék megoldás (intent fallback) le van tiltva. Teszteld a mikrofongombot engedélyezett, kompatibilis hangbeviteli billentyűzettel és anélkül is. Android 11-től ehhez az `AndroidManifest.xml` `<queries>` részében szerepelnie kell az `android.view.InputMethod` műveletnek.
- Ellenőrizd a kész APK engedélyeit: az `INTERNET` és a `RECORD_AUDIO` nem szerepelhet köztük.
- Nézd át a nyitott lint-jelzéseket. A release build nem futtat automatikus lint-ellenőrzést, ezért a sikeres fordítás nem jelenti azt, hogy nincs nyitott hiba.

## 2. Aláírt APK készítése

PowerShell 7-ben, a projekt gyökeréből, JDK 17-tel és a `PATH` változóban elérhető Android SDK Build Tools eszközökkel:

```powershell
$ks = Read-Host "Kulcstár teljes elérési útja a projekten kívül"
```

Csak az első kiadáskor, új kulcstárhoz:

```powershell
keytool -genkeypair -keystore $ks -alias release -keyalg RSA -keysize 3072 -validity 10000
```

Minden kiadáskor:

```powershell
$dir = "app\build\outputs\apk\release"
$apk = "$dir\argabor-release.apk"

.\gradlew.bat :app:testDebugUnitTest :app:assembleRelease &&
zipalign -P 16 -f -v 4 "$dir\app-release-unsigned.apk" "$dir\aligned.apk" &&
apksigner sign --ks $ks --ks-key-alias release --out $apk "$dir\aligned.apk" &&
apksigner verify --verbose --print-certs $apk &&
Get-FileHash $apk -Algorithm SHA256
```

A jelszavakat kizárólag a programok kérésére add meg. A kulcstárat és jelszavait ne tedd közzé; biztonságosan, elkülönítve mentsd őket. A frissítésekhez őrizd meg ugyanazt az aláírókulcsot. [Android aláírási dokumentáció](https://developer.android.com/tools/apksigner)

## 3. Terjesztési lehetőségek

**GitHub Releases – ingyenes:** a nyilvános tárolóba feltöltött, tesztelt commitból készíts verziócímkét, majd [új kiadást](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository). A béta címkéje `v1.42.0-beta.1`; jelöld előzetes kiadásként (pre-release). Mellékeld az ellenőrzött, aláírt APK-t, az SHA-256 ellenőrzőösszeget, a licencet és a változásjegyzéket. A leírásban szerepeljenek az alábbi ismert korlátok is. Debug APK-t ne publikálj.

**F-Droid – ingyenes:** külön azonosító, megkülönböztethető név, ikon, honosított szövegek, érdemi fejlesztések, aktív karbantartás és nyilvánosan fordítható szabad forráskód szükséges. A VoiceIME már forrásból fordul, előre fordított JAR nélkül; ez önmagában nem jelenti a felvétel elfogadását. Ellenőrizd a [befogadási feltételeket](https://f-droid.org/en/docs/Inclusion_Policy/), majd [kezdeményezd a felvételt](https://f-droid.org/en/docs/Submitting_to_F-Droid/). Eltérő aláírás esetén a kiadási csatornák közötti közvetlen frissítés nem működik.

**Google Play:** egyszeri 25 USD regisztrációs díj, személyazonosság-ellenőrzés, továbbá adott esetben eszközellenőrzés és kötelező tesztelés szükséges. [Hivatalos feltételek](https://support.google.com/googleplay/android-developer/answer/6112435)

**Android korlátozott terjesztés:** az [ingyenes fejlesztői fiók](https://developer.android.com/developer-verification/guides/limited-distribution) legfeljebb 50 külön engedélyezett készüléket támogat, személyazonosító okmány nélkül. Ez nem korlátlan nyilvános terjesztés.

Az Android fejlesztőazonosítás bevezetése 2026-ban négy országban indult, 2027-ben fokozatosan bővül. Kiadás előtt ellenőrizd az [aktuális ütemezést](https://developer.android.com/developer-verification).

## 4. Ismert korlátok és adatkezelés

Ezeket a kiadási leírásban is közöld:

- **MobilKincstár:** az alkalmazás egy Samsung készüléken, Android 16 alatt elutasította a billentyűzet korábbi debug változatát. **Nem állítjuk, hogy ezt a bétát elfogadja; sem a kiadás, sem az aláírás nem garantálja ezt.** Ha egy alkalmazás elutasítja, használd a telefon gyári billentyűzetét.
- **Tesztelés:** csak korlátozott számú eszközön és helyzetben történt, és maradtak nyitott lint-jelzések.
- **Engedélyek:** az alkalmazás nem kér `INTERNET` és `RECORD_AUDIO` engedélyt.
- **Helyi tanulás:** a billentyűzet a javaslatokhoz szavakat tárolhat az eszközön, és szavakat adhat az Android személyes szótárához. A jelszónak vagy személyre szabott tanulásból kizártnak jelölt mezőkben nem tanul, de ez az adott alkalmazás helyes jelölésétől függ.
- **Biztonsági mentés:** az Android mentése tartalmazhatja a billentyűzet beállításait (shared preferences). A mentés helye az eszköztől és a mentési fióktól függ.
- **Hangbevitel:** alapból ki van kapcsolva. Bekapcsolás után a mikrofongomb megpróbál átváltani egy kompatibilis Google hangbeviteli billentyűzetre. Ennek már telepítve kell lennie, és rendelkeznie kell a régebbi, `voice` típusú beviteli móddal; a billentyűzetet és ezt a módot is engedélyezni kell az Android beállításaiban. Az általános beszédfelismerő alkalmazások nem támogatottak, és nincs tartalék megoldás, ezért előfordulhat, hogy a gomb nem csinál semmit. A hangbeviteli billentyűzetre saját engedélyek és adatkezelési feltételek vonatkoznak; a hangot az interneten is továbbíthatja.

Ezek a megoldások csökkentenek bizonyos kockázatokat, de nem jelentenek teljes biztonságot. A kiadási leírásban se állíts ilyet.
