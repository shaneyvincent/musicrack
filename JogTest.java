package shy.rack;
class JogTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        check(Math.abs(Jog.arc(Math.PI-.01,-Math.PI+.01)-.02)<1e-8);
        check(Math.abs(Jog.arc(-Math.PI+.01,Math.PI-.01)+.02)<1e-8);
        check(Jog.target(-50,9000,-1,-1,false)==0);
        check(Jog.target(9500,9000,300,-1,false)==8999);
        check(Jog.target(400,9000,500,700,false)==500);
        check(Jog.target(900,9000,500,700,false)==699);
        check(Jog.target(510,9000,500,700,true)==650);
        check(Jog.target(710,9000,500,700,true)==710);
        check(Jog.target(9500,9000,500,700,true)==9000);
        System.out.println("Jog and trim tests passed");
    }
}
