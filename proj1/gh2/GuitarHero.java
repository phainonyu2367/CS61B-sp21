package gh2;
import edu.princeton.cs.algs4.StdAudio;
import edu.princeton.cs.algs4.StdDraw;

import java.util.ArrayList;

/**
 * A client that uses the synthesizer package to replicate a plucked guitar string sound
 */
public class GuitarHero {

    public static void main(String[] args) {
        /* create two guitar strings, for concert A and C */
        ArrayList<GuitarString> strings = new ArrayList<GuitarString>();
        for (int i = 0; i < 37; i++) {
            strings.add(new GuitarString(440 * Math.pow(2, (i - 24) / 12.0)));
        }

        String keyboard = "q2we4r5ty7u8i9op-[=zxdcfvgbnjmk,.;/' ";

        while (true) {

            /* check if the user has typed a key; if so, process it */
            if (StdDraw.hasNextKeyTyped()) {
                char key = StdDraw.nextKeyTyped();

                int idx = keyboard.indexOf(key);

                if (idx != -1) {
                    strings.get(idx).pluck();
                }
            }


            /* compute the superposition of samples */
            double sample = 0;
            for (int i = 0; i < 37; i++) {
                sample += strings.get(i).sample();
            }
            /* play the sample on standard audio */
            StdAudio.play(sample);
            /* advance the simulation of each guitar string by one step */
            for (int i = 0; i < 37; i++) {
                strings.get(i).tic();
            }

        }
    }
}
