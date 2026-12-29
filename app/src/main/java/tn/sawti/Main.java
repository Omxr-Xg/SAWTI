package tn.sawti;

import android.app.*;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.*;
import android.text.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int INK=0xff15394a, TEAL=0xff006b61, LIGHT=0xffdaefe9, WHITE=0xffffffff;
    static final String HELP="عاونّي بالله";
    LinearLayout list, root;
    ScrollView scroll;
    EditText draft;
    TextView status;
    Button fav;
    TextToSpeech engine;
    MediaPlayer player;
    Library library;
    boolean ready, simple;
    int page=-1;
    String pending, previous;

    int dp(int n){ return Math.round(n*getResources().getDisplayMetrics().density); }
    LinearLayout box(boolean horizontal){
        LinearLayout b=new LinearLayout(this);
        b.setOrientation(horizontal?0:1);
        return b;
    }
    void add(LinearLayout row,View v){
        boolean horizontal=row.getOrientation()==0;
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(horizontal?0:-1,-2,horizontal?1:0);
        p.setMargins(dp(3),dp(3),dp(3),dp(3));
        row.addView(v,p);
    }
    void paint(View v,int color){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(16));
        v.setBackground(bg);
    }
    Button button(LinearLayout row,String label,int color,Runnable action){
        Button b=new Button(this);
        b.setText(label);
        b.setTextSize(19);
        b.setTextColor(color==TEAL?WHITE:INK);
        b.setPadding(dp(5),dp(7),dp(5),dp(7));
        b.setMinimumHeight(dp(54));
        b.setMinHeight(dp(54));
        paint(b,color);
        b.setOnClickListener(v->action.run());
        add(row,b);
        return b;
    }
    String message(){return draft.getText().toString().trim();}
    void closeKeyboard(){
        getSystemService(InputMethodManager.class).hideSoftInputFromWindow(draft.getWindowToken(),0);
        draft.clearFocus();
    }
    void select(String s){
        closeKeyboard();
        draft.setText(s);
        draft.setSelection(s.length());
        show(-1);
    }
    void quick(String s){
        String before=previous==null?message():previous;
        select(s);
        previous=before;
        speak();
    }
    void phrase(String s){button(list,s,WHITE,()->select(s));}
    void show(int id){
        page=id;
        list.removeAllViews();
        scroll.scrollTo(0,0);
        if(id==-2){
            for(String s:library.suggest(message())) phrase(s);
        } else if(id>=0){
            button(list,"↪  رجوع",LIGHT,()->show(-1));
            for(String s:library.category(id)) phrase(s);
        } else if(simple){
            for(String s:new String[]{"يوجعني","بدّللي قعدتي","نحب نرتاح","نحب نحكي معاك"})
                phrase(s);
        } else {
            for(int i=0;i<6;i+=2){
                LinearLayout row=box(true);
                list.addView(row);
                for(int j=i;j<i+2;j++){
                    int k=j;
                    button(row,Words.titles[k],WHITE,()->show(k));
                }
            }
            for(String s:library.favorites()) phrase(s);
            button(list,"جُملي  ·  زيد ولا بدّل",LIGHT,this::managePhrase);
            button(list,"🎙  تسجيل للجملة المكتوبة",LIGHT,this::manageAudio);
        }
    }
    void updateStar(){
        fav.setText(library.favorites().contains(message())?"★":"☆");
        fav.setContentDescription(library.favorites().contains(message())?"نحّي من المفضّلة":"زيد للمفضّلة");
    }
    void toggle(){
        String s=message();
        if(s.isEmpty())return;
        library.toggle(s);
        updateStar();
        show(-1);
    }
    public void onCreate(Bundle state){
        super.onCreate(state);
        library=new Library(new AndroidStore(this));
        simple=library.simple();
        pending=state==null?null:state.getString("pending");
        root=box(false);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(0xfff2f6f5);
        root.setPadding(dp(8),dp(4),dp(8),dp(4));
        setContentView(root);
        getWindow().setStatusBarColor(INK);
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        LinearLayout fast=box(true);
        root.addView(fast);
        button(fast,"إي",LIGHT,()->quick("إي"));
        button(fast,"لا",0xffffebcd,()->quick("لا"));
        button(fast,"عاونّي",0xffffcfc9,()->quick(HELP));
        button(fast,"رجوع",WHITE,this::back);
        draft=new EditText(this);
        draft.setTextDirection(View.TEXT_DIRECTION_RTL);
        draft.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        draft.setHint("اكتب هنا بالتونسي…");
        draft.setTextColor(INK);
        draft.setHintTextColor(0xff55717a);
        draft.setTextSize(23);
        draft.setMaxLines(2);
        draft.setMinHeight(dp(62));
        draft.setPadding(dp(12),dp(6),dp(12),dp(6));
        draft.setImeHintLocales(new android.os.LocaleList(Locale.forLanguageTag("ar-TN")));
        paint(draft,WHITE);
        add(root,draft);
        LinearLayout actions=box(true);
        root.addView(actions);
        button(actions,"احكي",TEAL,this::speak);
        button(actions,"وقّف",WHITE,this::stop);
        button(actions,"امسح",WHITE,()->select(""));
        fav=button(actions,"☆",0xffffebcd,this::toggle);
        status=new TextView(this);
        status.setTextColor(INK);
        status.setGravity(Gravity.CENTER);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        status.setText("صوتي  ·  نحضّر في الصوت");
        add(root,status);
        scroll=new ScrollView(this);
        list=box(false);
        scroll.addView(list);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout modes=box(true);
        root.addView(modes);
        button(modes,"صوتي",LIGHT,()->{closeKeyboard();show(-1);});
        button(modes,"اقتراحات",WHITE,()->show(-2));
        button(modes,simple?"الكلّ":"تبسيط",WHITE,()->{
            simple=!simple;
            library.setSimple(simple);
            ((Button)modes.getChildAt(2)).setText(simple?"الكلّ":"تبسيط");
            closeKeyboard();show(-1);
        });
        draft.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
            public void afterTextChanged(Editable e){previous=null;updateStar();show(e.length()==0?-1:-2);}
        });
        select(state==null?"":state.getString("draft",""));
        engine=new TextToSpeech(this,result->root.post(()->initVoice(result)));
    }
    void initVoice(int result){
        if(isDestroyed())return;
        engine.setOnUtteranceProgressListener(new UtteranceProgressListener(){
            public void onStart(String id){}
            public void onDone(String id){}
            public void onError(String id){status.post(()->status.setText("الصوت ما خدمش، ورّي الجملة"));}
        });
        if(result==TextToSpeech.SUCCESS){
            Set<Voice> voices=engine.getVoices();
            Voice best=null;
            if(voices!=null)for(Voice v:voices){
                if(!v.isNetworkConnectionRequired() && "ar".equals(v.getLocale().getLanguage())
                    && (v.getFeatures()==null || !v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED))){
                    best=v;
                    if("TN".equals(v.getLocale().getCountry()))break;
                }
            }
            ready=best!=null && engine.setVoice(best)==TextToSpeech.SUCCESS;
        }
        status.setText(ready?"صوت عربي محلّي":"ما فماش صوت عربي محلّي، تنجّم تزيد تسجيل");
    }
    void stop(){
        if(engine!=null)engine.stop();
        if(player!=null){player.release();player=null;}
    }
    void speak(){
        stop();
        String s=message();
        if(s.isEmpty())return;
        String uri=library.clip(s);
        if(uri!=null){
            try{
                player=new MediaPlayer();
                player.setOnPreparedListener(p->p.start());
                player.setOnErrorListener((p,a,b)->{status.setText("التسجيل ما خدمش");stop();return true;});
                player.setDataSource(this,Uri.parse(uri));
                player.prepareAsync();
                status.setText("تسجيل شخصي");
                return;
            }catch(Exception e){stop();status.setText("التسجيل ما خدمش");return;}
        }
        if(!ready || engine.speak(s,TextToSpeech.QUEUE_FLUSH,null,"phrase")==TextToSpeech.ERROR)
            status.setText("الصوت موش متوفّر، ورّي الجملة");
        else status.setText("صوت عربي محلّي");
    }
    void managePhrase(){
        String s=message();
        if(!library.personal(s)){chooseCategory(null,s);return;}
        new AlertDialog.Builder(this).setTitle(s).setItems(
            new String[]{"بدّل الجملة","بدّل الموضوع","امسح الجملة"},(dialog,i)->{
                if(i==1){chooseCategory(s,s);return;}
                if(i==2){
                    new AlertDialog.Builder(this).setMessage("نمسح الجملة من جُملي والمفضّلة وننحّي الربط بالتسجيل؟")
                        .setNegativeButton("لا",null).setPositiveButton("إي",(d,w)->{
                            stop();library.delete(s);select("");
                        }).show();
                    return;
                }
                EditText edit=new EditText(this);
                edit.setTextDirection(View.TEXT_DIRECTION_RTL);
                edit.setText(s);
                new AlertDialog.Builder(this).setView(edit)
                    .setMessage("كي تبدّل الجملة، يتنحّى الربط بالتسجيل القديم")
                    .setNegativeButton("رجوع",null)
                    .setPositiveButton("اختار الموضوع",(d,w)->chooseCategory(s,edit.getText().toString())).show();
            }).show();
    }
    void chooseCategory(String original,String value){
        if(Words.key(value).isEmpty()){status.setText("اكتب جملة قبل");return;}
        new AlertDialog.Builder(this).setTitle(value).setItems(Words.titles,(d,i)->{
            if(library.put(original,value,i)){
                stop();select(value.trim());show(i);status.setText("تسجّلت الجملة");
            }else status.setText("الجملة موجودة قبل");
        }).show();
    }
    void manageAudio(){
        if(Words.key(message()).isEmpty()){status.setText("اختار جملة قبل");return;}
        String s=message();
        new AlertDialog.Builder(this).setTitle(s).setItems(new String[]{"اختار تسجيل من التليفون","نحّي الربط بالتسجيل"},(d,i)->{
            if(i==1){library.link(s,null);status.setText("تنحّى الربط");return;}
            pending=s;
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("audio/*").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_LOCAL_ONLY,true),8);
        }).show();
    }
    protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(code!=8 || result!=RESULT_OK || data==null || pending==null)return;
        Uri uri=data.getData();
        try{
            getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            library.link(pending,uri.toString());
            status.setText("التسجيل مربوط بالجملة");
        }catch(SecurityException e){status.setText("ما نجّمتش نربط التسجيل");}
    }
    void back(){
        stop();
        if(previous!=null)select(previous);
        else {closeKeyboard();show(-1);}
    }
    public void onBackPressed(){if(page==-1)super.onBackPressed();else back();}
    protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);b.putString("draft",message());b.putString("pending",pending);
    }
    protected void onDestroy(){stop();if(engine!=null)engine.shutdown();super.onDestroy();}
}
