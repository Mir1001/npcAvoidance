# NPC izogibanje

libGDX demo: krogci gredo proti cilju in se pri tem odbijajo med seboj ter od mirujočih ovir. Ozadje je belo. Ob polju je legenda z barvo, imenom in številom vsake vrste.

To ni implementacija knjižnice RVO2. Sila je preprosti odboj iz izvirnega gista. RVO2 je spodaj naveden kot referenca za recipročno izogibanje, ki ga ta primer ne računa.

## Zagon

Potreben je JDK 17.

```bash
./gradlew lwjgl3:run
```

Gradle na macOS sam doda `-XstartOnFirstThread`. Delovni imenik zagona je `assets` (pisava Roboto).

## Upravljanje

| Dejanje | Učinek |
| --- | --- |
| Levi klik v polje | Cilj vodje |
| Start / Stop | Tek ali pavza |
| Presledek | Isto kot Start / Stop |
| Shake | Razmeče vse krogce in na novo izžreba število majhnih, srednjih in velikih ovir |
| S | Isto kot Shake |

Naključni cilj ne pade v odboj ovire, sicer agent do njega ne more priti. Klik cilj postavi tja, kamor klikneš, tudi če je to na oviri.

Vodja pušča sled. Sledilci lovijo točko tik pred njim. Ovire stojijo. Notranja pika na krogcu pomeni oviro.

## Video

Posnetek je v [`doc/examplerun.mp4`](doc/examplerun.mp4) (izvor `doc/examplerun.mov`). Povezava na datoteko v repozitoriju, tudi `raw`, se v README-ju ne predvaja. GitHub predvajalnik prikaže samo pri naslovu, ki ga dobiš, ko video povlečeš v urejevalnik na spletu.

1. Odpri ta README na GitHubu in klikni svinčnik.
2. Povleci `doc/examplerun.mp4` v besedilo. Datoteka je pod 10 MB, kar je meja brezplačnega računa.
3. GitHub vstavi naslov oblike `https://github.com/user-attachments/assets/...`. Pustí ga na svoji vrstici, brez `<video>` in brez `raw`.
4. Shrani.

## Viri

Izvirno obnašanje (enotski vektor proti cilju plus odboj `padding² / razdalja²`):

- Michael Fogleman, *Collision Avoidance* (2014). <https://gist.github.com/fogleman/436e19a22f570f1cce2f>

Recipročno izogibanje trkom za več agentov (ORCA), knjižnica RVO2:

- Jur van den Berg, Stephen J. Guy, Jamie Snape, Ming C. Lin in Dinesh Manocha, *RVO2 Library: Reciprocal Collision Avoidance for Real-Time Multi-Agent Simulation*. University of North Carolina at Chapel Hill. <https://gamma.cs.unc.edu/RVO2/>

Pisava v vmesniku je [Roboto](https://github.com/googlefonts/roboto) (Apache License 2.0). Besedilo licence je v `assets/fonts/LICENSE.txt`.
