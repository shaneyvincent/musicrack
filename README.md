# Music Rack · SHYDJ

Play local songs offline on Android, then take a four-bar phrase apart without leaving the player. Open a track, tap **LOOP**, set a cue and turn the jog wheel to adjust the loop.

**0.60 free beta · Android 10+**  
[Android download](https://s-h-y.com/musicrack?utm_source=github) · [SHA-256](https://s-h-y.com/apps/Music-Rack-SHA256.txt) · [Mac browser player](https://s-h-y.com/apps/Music-Rack-Mac.html) · [Instagram](https://www.instagram.com/musicrackapp/) · [X](https://x.com/musicrackapp) · [Email](mailto:musicrack@s-h-y.com)

<p><img src="rack-060-library.png" width="30%" alt="Local music library"> <img src="rack-060-deck.png" width="30%" alt="SHYDJ deck with waveform"> <img src="rack-060-loop.png" width="30%" alt="Loop controls"></p>

## How quickly should the deck respond?

A short audio queue makes a jog gesture feel immediate, but it gives the player less time to deliver the next samples. Version 0.60 starts with 32 ms queued, then requests 12 ms on the tested Pixel 7 speaker after a clean start. The deck can use the first 2.2 seconds of audio while the rest of the window fills.

| Matched Pixel 7 trials | 0.55 | Setting selected for 0.60 |
| --- | ---: | ---: |
| First usable deck | 252.5 ms | 179.5 ms |
| CUE to estimated output | 84.75 ms | 76 ms |
| Jog to estimated output | 85.05 ms | 77.25 ms |
| Underruns across both runs | 16 | 0 |
| Library visible | 192.5 ms | 199.5 ms |

The 8 ms setting opened the deck another 9 ms sooner but recorded 17 underruns. I chose the 12 ms setting for uninterrupted playback. The comparison used the same loop and speaker in forward and reverse test order. Output timestamps exclude physical touch and acoustic delay. These results describe one device and a test build.

## Run the deck timing tests

The Java sample tracks which audio block the listener should hear when a gesture changes the playhead. [ScreenPath](ScreenPath.java) maps queued samples to screen position. [DisplayFrames](DisplayFrames.java) accounts for presentation timing and [Jog](Jog.java) handles rotation and loop boundaries.

From the repository root with a JDK installed, run

```sh
mkdir -p out
javac -d out Jog.java DisplayFrames.java ScreenPath.java JogTest.java DeckClockTest.java
java -cp out shy.rack.JogTest
java -cp out shy.rack.DeckClockTest
```

The clock test compares 30,000 mixed events per configuration with a sample-by-sample reference at 44.1 and 48 kHz across three queue depths. All six configurations and the jog and trim checks passed. This isolated sample runs without Android. The full app and browser player are distributed through [SHY](https://s-h-y.com/links).
