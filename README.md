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

Kratek posnetek od zagona do konca (Start/Stop, klik na cilj, Shake, ustavitev) lahko predvajaš neposredno v tem README-ju. GitHub mp4 na svoji vrstici prikaže predvajalnik. Ko je datoteka naložena, zamenjaj vrstico spodaj z njenim URL-jem:

`VIDEO`

## Viri

Izvirno obnašanje (enotski vektor proti cilju plus odboj `padding² / razdalja²`):

- Michael Fogleman, *Collision Avoidance* (2014). <https://gist.github.com/fogleman/436e19a22f570f1cce2f>

Recipročno izogibanje trkom za več agentov (ORCA), knjižnica RVO2:

- Jur van den Berg, Stephen J. Guy, Jamie Snape, Ming C. Lin in Dinesh Manocha, *RVO2 Library: Reciprocal Collision Avoidance for Real-Time Multi-Agent Simulation*. University of North Carolina at Chapel Hill. <https://gamma.cs.unc.edu/RVO2/>

Pisava v vmesniku je [Roboto](https://github.com/googlefonts/roboto) (Apache License 2.0). Besedilo licence je v `assets/fonts/LICENSE.txt`.
