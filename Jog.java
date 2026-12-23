package shy.rack;

final class Jog {
    static final int[] TURN_MS={600,1000,1800,3200};
    static double wrap(double ms,int in,int out){
        if(in<0||out<=in)return ms;
        double offset=(ms-in)%(out-in);
        return in+(offset<0?offset+out-in:offset);
    }
    static double turn(double from,double to,int sensitivity){
        return arc(from,to)*TURN_MS[sensitivity]/(2*Math.PI);
    }
    static double bound(double position,int duration,int in,int out,boolean trim){
        if(trim&&out>in)return Math.max(in+150,Math.min(duration,position));
        if(out>in&&in>=0)return position; // Keep direction through the IN/OUT seam.
        return Math.max(0,Math.min(duration-1,position));
    }
    static int clamp(int t,int low,int high){return Math.max(low,Math.min(high,t));}
    static double arc(double from,double to){
        double delta=to-from;
        return delta>Math.PI?delta-2*Math.PI:delta< -Math.PI?delta+2*Math.PI:delta;
    }
    static int target(int t,int duration,int in,int out,boolean trim){
        if(trim&&out>=0)return clamp(t,in+150,duration);
        if(out>=0)return clamp(t,in,out-1);
        return clamp(t,0,duration-1);
    }
}
