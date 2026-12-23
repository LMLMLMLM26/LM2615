package fr.local.bingo;
import android.content.*;import android.database.*;import android.database.sqlite.*;import java.util.*;
public class Store extends SQLiteOpenHelper {
 Store(Context c){super(c,"bingo.db",null,1);} public void onCreate(SQLiteDatabase d){
 d.execSQL("CREATE TABLE goals(id INTEGER PRIMARY KEY AUTOINCREMENT,year INTEGER NOT NULL,text TEXT NOT NULL,status INTEGER DEFAULT 0,position INTEGER NOT NULL)");
 d.execSQL("CREATE TABLE rewards(id INTEGER PRIMARY KEY AUTOINCREMENT,year INTEGER NOT NULL,text TEXT NOT NULL,used INTEGER DEFAULT 0)");
 d.execSQL("CREATE TABLE claims(id INTEGER PRIMARY KEY AUTOINCREMENT,year INTEGER NOT NULL,line TEXT NOT NULL,reward TEXT NOT NULL,UNIQUE(year,line))");
 d.execSQL("CREATE TABLE config(year INTEGER PRIMARY KEY,side INTEGER NOT NULL,locked INTEGER DEFAULT 0)");
 d.execSQL("CREATE TABLE history(id INTEGER PRIMARY KEY AUTOINCREMENT,year INTEGER NOT NULL,text TEXT NOT NULL,status INTEGER NOT NULL)");
 d.execSQL("CREATE TABLE meta(key TEXT PRIMARY KEY,value TEXT)");
 }public void onUpgrade(SQLiteDatabase d,int a,int b){}
 Cursor q(String sql,String... args){return getReadableDatabase().rawQuery(sql,args);} void run(String sql,Object... args){getWritableDatabase().execSQL(sql,args);}
 int count(String sql,String...args){try(Cursor c=q(sql,args)){return c.moveToFirst()?c.getInt(0):0;}}
 String val(String sql,String...args){try(Cursor c=q(sql,args)){return c.moveToFirst()?c.getString(0):null;}}
 int side(int y){return count("SELECT side FROM config WHERE year=?",String.valueOf(y));}
 boolean exists(int y){return count("SELECT count(*) FROM config WHERE year=?",String.valueOf(y))>0;}
 boolean locked(int y){return count("SELECT locked FROM config WHERE year=?",String.valueOf(y))==1;}
 void create(int y,int side){if(!exists(y))run("INSERT INTO config(year,side) VALUES(?,?)",y,side);}
 void lock(int y){run("UPDATE config SET locked=1 WHERE year=?",y);}
 int goals(int y){return count("SELECT count(*) FROM goals WHERE year=?",String.valueOf(y));}
 void addGoal(int y,String text){int n=goals(y),side=side(y);if(side>0&&n<side*side)run("INSERT INTO goals(year,text,position) VALUES(?,?,?)",y,text,n);}
 void setStatus(long id,int status){run("UPDATE goals SET status=? WHERE id=?",status,id);}
 void saveHistory(int y){if(count("SELECT count(*) FROM history WHERE year=?",String.valueOf(y))>0)return;
 run("INSERT INTO history(year,text,status) SELECT year,text,status FROM goals WHERE year=?",y);}
 void resetTest(){run("DELETE FROM claims");run("UPDATE goals SET status=0");run("UPDATE rewards SET used=0");run("DELETE FROM history");run("UPDATE config SET locked=0");}
 void shuffle(int y){ArrayList<Long> ids=new ArrayList<>();try(Cursor c=q("SELECT id FROM goals WHERE year=? ORDER BY position",String.valueOf(y))){while(c.moveToNext())ids.add(c.getLong(0));}Collections.shuffle(ids);for(int i=0;i<ids.size();i++)run("UPDATE goals SET position=? WHERE id=?",i,ids.get(i));}
 void rollover(int year){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{
 // Snapshot each finished year before creating the next one.
 for(int y=year-1;y>=year-100;y--){if(exists(y)){lock(y);saveHistory(y);}}
 if(!exists(year)){int s=side(year-1);if(s==0)s=4;create(year,s);}
 d.setTransactionSuccessful();}finally{d.endTransaction();}}
}
