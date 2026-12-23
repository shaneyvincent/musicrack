package shy.rack;

import java.util.Random;

/** Compare the screen with a sample-by-sample reference on a track that
 * restarts, scratches and wraps while older samples are still queued. */
public final class DeckClockTest {
    private static void exercise(int hz,int queue){
        int block=hz/250, a=6107,b=7982;
        ScreenPath path=new ScreenPath();
        int[] ring=new int[32768];
        int n=0, phase=0, direction=1;
        int span=(int)Math.round((b-a)*hz*.001);
        Random random=new Random(497);
        for(int event=0;event<30000;event++){
            // Include commands faster than output capacity and partial writes.
            if(event%31==0){phase=0;direction=1;}
            else if(event%7==0)direction=random.nextInt(11)-5;
            int length=block-random.nextInt(block/2);
            path.add(n,length,a+phase*1000d/hz,direction*1000d/hz,a,b);
            for(int i=0;i<length;i++){
                ring[n++ & 32767]=a+phase*1000/hz;
                phase=Math.floorMod(phase+direction,span);
            }
            int heard=Math.max(0,n-queue*block-random.nextInt(block));
            int lead=DisplayFrames.offset(random.nextInt(27),5*(random.nextInt(33)-16));
            int at=Math.max(0,Math.min(n-1,heard+(int)Math.round(lead*hz*.001)));
            int expected=ring[at & 32767], actual=path.at(heard,hz,lead);
            int delta=Math.abs(expected-actual);
            if(actual<a||actual>=b||Math.min(delta,b-a-delta)>1)
                throw new AssertionError("block "+event+" at "+hz+" Hz expected "+expected+" got "+actual);
        }
        System.out.println("PASS "+hz+" Hz "+queue+"-block queue, 30000 mixed CUE, jog, wrap and partial writes");
    }
    public static void main(String[] args){
        for(int hz:new int[]{44100,48000})for(int q:new int[]{4,7,12})exercise(hz,q);
    }
}
