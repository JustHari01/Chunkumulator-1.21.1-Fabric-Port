import me.duncanruns.chunkumulator.Pacer;
public class PacerTest {
 static void check(boolean v) { if(!v) throw new AssertionError(); }
 public static void main(String[] args) {
  Pacer slow=new Pacer(), fast=new Pacer();
  slow.sent(0,true); check(!slow.ready(100000000L)); check(slow.ready(160000000L));
  slow.sent(160000000L,true); check(!slow.ready(700000000L));
  slow.ack(650000000L); check(slow.limit()==12);
  slow.ack(850000000L); check(slow.limit()==9);
  for(int i=0;i<20;i++){slow.sent(0,true);slow.ack(900000000L);}
  check(slow.limit()==8 && fast.limit()==16);
  fast.sent(0,false);fast.ack(1000000L);check(fast.limit()==16);
  fast.sent(0,true);fast.ack(1000000L);check(fast.limit()==64);
  fast.ack(0);check(fast.ready(0));
  System.out.println("PASS timing, two in flight, isolation, floor, ceiling, partial and stray ACK");
 }
}
