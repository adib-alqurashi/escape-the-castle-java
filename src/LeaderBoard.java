public class LeaderBoard {
    public static class Record {String name;int score;Record(String n,int s){name=n;score=s;}}
    private SimpleList<Record> records=new SimpleList<Record>();
    public void add(String n,int s){records.add(new Record(n,s));}
    public void display(){System.out.println("Rank Name Score");for(int i=0;i<records.size();i++)for(int j=i+1;j<records.size();j++){Record a=records.get(i),b=records.get(j);if(b.score>a.score||(b.score==a.score&&b.name.compareTo(a.name)<0)){records.get(i);Record t=a;replace(i,b);replace(j,t);}}int rank=0,prev=Integer.MIN_VALUE;for(int i=0;i<records.size();i++){Record r=records.get(i);if(r.score!=prev)rank=i+1;System.out.println(rank+" "+r.name+" "+r.score);prev=r.score;}}
    private void replace(int i,Record r){ // list has no set; rebuild via temporary list
        SimpleList<Record> x=new SimpleList<Record>();for(int k=0;k<records.size();k++)x.add(k==i?r:records.get(k));records=x;
    }
}
