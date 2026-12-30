package app;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import android.widget.Toast;
public class Main extends Activity {
 WebView w; ValueCallback<Uri[]> cb; String dados;
 protected void onCreate(Bundle b){
  super.onCreate(b); w=new WebView(this); w.setBackgroundColor(0xff0f1117); setContentView(w);
  w.getSettings().setJavaScriptEnabled(true); w.getSettings().setDomStorageEnabled(true);
  w.getSettings().setMediaPlaybackRequiresUserGesture(false); w.addJavascriptInterface(this,"Android");
  w.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    if("layka-history-mode.github.io".equals(r.getUrl().getHost()))return false;
    try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){}
    return true;}
   public void onPageFinished(WebView v,String u){
    v.evaluateJavascript("window.backup=()=>Android.salvar(JSON.stringify({app:'history-mode',version:1,stories}))",null);}
  });
  w.setWebChromeClient(new WebChromeClient(){
   public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){
    if(cb!=null)cb.onReceiveValue(null); cb=c;
    Intent i=new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE);
    i.setType(String.join(",",p.getAcceptTypes()).contains("image")?"image/*":"*/*");
    i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,p.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);
    startActivityForResult(i,1); return true;}
  });
  w.loadUrl("https://layka-history-mode.github.io/layka/");
 }
 @JavascriptInterface public void ouvir(){runOnUiThread(()->{
  try{startActivityForResult(new Intent("android.speech.action.RECOGNIZE_SPEECH").putExtra("android.speech.extra.LANGUAGE_MODEL","free_form").putExtra("android.speech.extra.LANGUAGE","pt-BR"),3);}
  catch(Exception e){Toast.makeText(this,"Sem reconhecimento de voz",1).show();w.evaluateJavascript("ouviu('')",null);}});}
 @JavascriptInterface public void salvar(String json){
  dados=json;
  startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,"layka-backup.json"),2);
 }
 protected void onActivityResult(int q,int r,Intent d){
  boolean ok=r==RESULT_OK&&d!=null;
  if(q==1&&cb!=null){
   Uri[] u=null;
   if(ok&&d.getClipData()!=null){u=new Uri[d.getClipData().getItemCount()];for(int i=0;i<u.length;i++)u[i]=d.getClipData().getItemAt(i).getUri();}
   else if(ok&&d.getData()!=null)u=new Uri[]{d.getData()};
   cb.onReceiveValue(u); cb=null;
  }
  if(q==3){
   java.util.ArrayList<String> l=ok?d.getStringArrayListExtra("android.speech.extra.RESULTS"):null;
   w.evaluateJavascript("ouviu("+org.json.JSONObject.quote(l==null||l.isEmpty()?"":l.get(0))+")",null);
  }
  if(q==2&&ok){
   try(java.io.OutputStream o=getContentResolver().openOutputStream(d.getData())){o.write(dados.getBytes("UTF-8"));Toast.makeText(this,"Backup salvo",1).show();}
   catch(Exception e){Toast.makeText(this,"Falha ao salvar",1).show();}
  }
 }
 public void onBackPressed(){w.evaluateJavascript("menu.open?(menu.close(),1):0",x->{if(!"1".equals(x))finish();});}
}
