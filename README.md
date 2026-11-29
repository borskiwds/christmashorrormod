# Mroczne Święta – świąteczny horror (Fabric 1.21.11)

Mod + resource pack. Minecraft **1.21.11**, Fabric Loader 0.18.4+, Fabric API 0.141.1+1.21.11, Java 21, mappingi Yarn 1.21.11+build.4.

## Co jest w środku
- **Krampus** (`mroczne_swieta:krampus`) – 50 HP, 7 obrażeń, rozmiar x1.2, odporny na ogień, własna tekstura (model zombie).
  Trafienie go w gracza daje Spowolnienie + Ciemność. Spawnuje się naturalnie w śnieżnych biomach.
- **Przeklęty Prezent** – prawy klik: 40% zasadzka Krampusa (+ Ciemność), 60% laski cukrowe i węgiel.
- **Przeklęta Laska Cukrowa** – jedzenie: Szybkość II (10 s) kosztem Ciemności (6 s).
- **Rózga Krampusa** – miecz (poziom żelaza), rzadki drop z Krampusa.
- **Klimat nocny** – w śnieżnych biomach w nocy: dzwonki za plecami gracza i rzadkie pojawienie się Krampusa w oddali (max 1 w pobliżu).
- Własne dźwięki (.ogg): dzwonki, warczenie, ryk, zbudzony prezent.
- Zakładka kreatywna „Mroczne Święta”. Komenda: `/summon mroczne_swieta:krampus`, `/give @s mroczne_swieta:cursed_present`.

## Resource pack (`resourcepack/MroczneSwieta-ResourcePack`, format 75 dla 1.21.11)
Zimna, trupia trawa, krwistoczerwone liście, śnieg z plamami krwi, świąteczno-horrorowe teksty na ekranie tytułowym (splashes), kilka zmienionych nazw przedmiotów (PL/EN).
Wrzuć ZIP do `.minecraft/resourcepacks`. Tekstury samego moda są już w JAR-ze.

## Budowanie
```
gradle wrapper --gradle-version 9.2.1   # jednorazowo, jeśli nie masz gradlew
./gradlew build                          # JAR: build/libs/mroczne-swieta-1.0.0.jar
./gradlew runClient                      # test w grze
```
Najłatwiej: otwórz folder w IntelliJ IDEA (JDK 21) – sam zaimportuje Gradle.

## Własne tekstury / dźwięki
`python3 tools/generate_assets.py` generuje wszystko od nowa (Pillow, numpy, ffmpeg). Możesz też po prostu podmienić pliki PNG/OGG.
Tekstura Krampusa: `src/main/resources/assets/mroczne_swieta/textures/entity/krampus.png` (układ 64x64 jak zombie).
