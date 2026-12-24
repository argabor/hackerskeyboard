# Argabor Hacker’s Keyboard – kiadási útmutató

Az új alkalmazás azonosítója `io.github.argabor.hackerskeyboard`, az [eredeti Hacker’s Keyboard](https://github.com/klausw/hackerskeyboard) azonosítója `org.pocketworkstation.pckeyboard`. A két alkalmazás egymás mellett telepíthető; az új változat nem frissíti az eredetit. A debug és a release változat viszont azonos csomagnevű, eltérő aláírás esetén a debug változatot el kell távolítani, ami törli a saját beállításait.

## 1. Kiadás előtti ellenőrzés

- Növeld az `app/build.gradle` fájlban a `versionCode` értékét, és aktualizáld a `versionName` mezőt.
- Teszteld a telepítést, a billentyűzet engedélyezését, a magyar kiosztást és a frissítést.
- Az [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) szerint mellékeld a licencet, őrizd meg az eredeti szerzői jogi és alkalmazandó `NOTICE` közleményeket. Minden módosított fájlban jól láthatóan jelezd a módosítást.
- Ellenőrizd az `app/libs/voiceimeutils.jar` eredetét, licencét, forráskódját és továbbterjeszthetőségét. Tisztázatlan jogosultság esetén ne terjeszd.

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

**GitHub Releases – ingyenes:** a nyilvános tárolóba feltöltött, tesztelt commitból készíts verziócímkét, majd [új kiadást](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository). Mellékeld az ellenőrzött, aláírt APK-t, az SHA-256 ellenőrzőösszeget, a licencet és a változásjegyzéket. Debug APK-t ne publikálj.

**F-Droid – ingyenes:** külön azonosító, megkülönböztethető név, ikon, honosított szövegek, érdemi fejlesztések, aktív karbantartás és nyilvánosan fordítható szabad forráskód szükséges. A JAR-t lehetőleg forrásból fordítsd. Ellenőrizd a [befogadási feltételeket](https://f-droid.org/en/docs/Inclusion_Policy/), majd [kezdeményezd a felvételt](https://f-droid.org/en/docs/Submitting_to_F-Droid/). Eltérő aláírás esetén a kiadási csatornák közötti közvetlen frissítés nem működik.

**Google Play:** egyszeri 25 USD regisztrációs díj, személyazonosság-ellenőrzés, továbbá adott esetben eszközellenőrzés és kötelező tesztelés szükséges. [Hivatalos feltételek](https://support.google.com/googleplay/android-developer/answer/6112435)

**Android korlátozott terjesztés:** az [ingyenes fejlesztői fiók](https://developer.android.com/developer-verification/guides/limited-distribution) legfeljebb 50 külön engedélyezett készüléket támogat, személyazonosító okmány nélkül. Ez nem korlátlan nyilvános terjesztés.

Az Android fejlesztőazonosítás bevezetése 2026-ban négy országban indult, 2027-ben fokozatosan bővül. Kiadás előtt ellenőrizd az [aktuális ütemezést](https://developer.android.com/developer-verification).

**A kiadás és az aláírás nem garantálja, hogy a MobilKincstár elfogadja a billentyűzetet.**
