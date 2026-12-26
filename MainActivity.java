package com.vira.javabox;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.Intent;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public class MainActivity extends Activity {
    private final int BG=Color.rgb(8,9,20), PANEL=Color.rgb(21,25,43), PURPLE=Color.rgb(151,75,255), WHITE=Color.WHITE, MUTED=Color.rgb(170,174,198);
    private LinearLayout root, list;
    private final ArrayList<Game> games=new ArrayList<>();
    private static final int PICK_JAR=42;

    static class Game {
        String name, midlet, version, profile, config, path;
        long bytes;
        Game(String n,String m,String v,String p,String c,String f,long b){name=n;midlet=m;version=v;profile=p;config=c;path=f;bytes=b;}
    }

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);build();copyBundledGame();}

    private GradientDrawable shape(int color,int stroke,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);
        if(stroke!=0)d.setStroke(1,stroke);return d;
    }
    private TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private Button button(String s){
        Button b=new Button(this);b.setText(s);b.setTextColor(WHITE);b.setAllCaps(false);
        b.setBackground(shape(PURPLE,0,28));return b;
    }
    private void build(){
        ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(20,22,20,22);
        root.setBackgroundColor(BG);scroll.addView(root);setContentView(scroll);
        TextView brand=label("VIRA  javaBox",27,WHITE,true);root.addView(brand);
        TextView subtitle=label("JAVA ME GAME LIBRARY  •  TOUCH EDITION",11,0xff55d9e8,true);root.addView(subtitle);
        TextView hero=label("بازی‌های Java ME را در یک کتابخانه جمع کن و اجرا کن.",18,WHITE,true);hero.setPadding(0,24,0,18);root.addView(hero);
        Button add=button("＋ افزودن فایل JAR");root.addView(add,new LinearLayout.LayoutParams(-1,58));
        add.setOnClickListener(v->pickJar());
        TextView section=label("کتابخانه بازی‌ها",19,WHITE,true);section.setPadding(0,24,0,10);root.addView(section);
        list=new LinearLayout(this);list.setOrientation(1);root.addView(list);
        TextView note=label("موتور Java ME هنوز به این اسکلت متصل نشده است. اجرای بازی بعد از ادغام سورس J2ME Loader فعال می‌شود.",13,MUTED,false);
        note.setPadding(0,20,0,12);root.addView(note);
        render();
    }
    private void copyBundledGame(){
        try{
            File dir=new File(getFilesDir(),"games");if(!dir.exists())dir.mkdirs();
            File target=new File(dir,"godofwarbe_r6x3v6to.jar");
            if(!target.exists()){
                InputStream in=getAssets().open("games/godofwarbe_r6x3v6to.jar");
                FileOutputStream out=new FileOutputStream(target);byte[] buf=new byte[8192];int n;
                while((n=in.read(buf))>0)out.write(buf,0,n);in.close();out.close();
            }
            addGame(target);
        }catch(Exception e){Toast.makeText(this,"فایل نمونه در assets موجود نیست",Toast.LENGTH_LONG).show();}
    }
    private void pickJar(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);
        i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/java-archive","application/zip","application/octet-stream"});startActivityForResult(i,PICK_JAR);
    }
    @Override protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);if(req==PICK_JAR&&res==RESULT_OK&&data!=null){
            Uri u=data.getData();try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);
                String name=queryName(u);File dir=new File(getFilesDir(),"games");dir.mkdirs();File out=new File(dir,name.endsWith(".jar")?name:name+".jar");
                InputStream in=getContentResolver().openInputStream(u);FileOutputStream os=new FileOutputStream(out);byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)os.write(buf,0,n);in.close();os.close();addGame(out);
            }catch(Exception e){Toast.makeText(this,"خواندن فایل ناموفق بود: "+e.getMessage(),Toast.LENGTH_LONG).show();}
        }
    }
    private String queryName(Uri u){
        try(Cursor c=getContentResolver().query(u,null,null,null,null)){if(c!=null&&c.moveToFirst()){int ix=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(ix>=0)return c.getString(ix);}}return "game.jar";
    }
    private void addGame(File f){
        try(ZipFile z=new ZipFile(f)){
            ZipEntry e=z.getEntry("META-INF/MANIFEST.MF");if(e==null)throw new IOException("Manifest not found");
            String text=new String(readAll(z.getInputStream(e)),"UTF-8");
            String name=field(text,"MIDlet-Name");String midlet=field(text,"MIDlet-1");
            if(midlet.contains(","))midlet=midlet.substring(midlet.lastIndexOf(',')+1).trim();
            games.removeIf(g->g.path.equals(f.getAbsolutePath()));
            games.add(new Game(name.isEmpty()?f.getName():name,midlet,field(text,"MIDlet-Version"),field(text,"MicroEdition-Profile"),field(text,"MicroEdition-Configuration"),f.getAbsolutePath(),f.length()));
            render();
        }catch(Exception ex){Toast.makeText(this,"فایل JAR معتبر نیست: "+ex.getMessage(),Toast.LENGTH_LONG).show();}
    }
    private byte[] readAll(InputStream in)throws IOException{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))>0)o.write(b,0,n);return o.toByteArray();}
    private String field(String m,String k){for(String l:m.split("\\r?\\n"))if(l.startsWith(k+":"))return l.substring(k.length()+1).trim();return "";}
    private void render(){
        list.removeAllViews();for(Game g:games){
            LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(16,14,16,14);card.setBackground(shape(PANEL,0xff51406f,22));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=12;list.addView(card,cp);
            TextView n=label("🎮  "+g.name,17,WHITE,true);card.addView(n);
            card.addView(label("JAR  •  "+(g.bytes/1024)+" KB  •  "+g.version,12,MUTED,false));
            card.addView(label(g.profile+" / "+g.config+"  •  "+g.midlet,11,MUTED,false));
            Button launch=button("اجرای بازی");card.addView(launch,new LinearLayout.LayoutParams(-1,50));
            launch.setOnClickListener(v->Toast.makeText(this,"برای اجرا باید موتور J2ME Loader در این پروژه ادغام شود.",Toast.LENGTH_LONG).show());
        }
        if(games.isEmpty())list.addView(label("هنوز بازی‌ای اضافه نشده است.",14,MUTED,false));
    }
}
