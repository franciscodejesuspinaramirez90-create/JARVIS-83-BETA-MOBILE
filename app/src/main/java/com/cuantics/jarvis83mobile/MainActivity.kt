package com.cuantics.jarvis83mobile

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var mode = "adult"
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private lateinit var history: LinearLayout
    private lateinit var command: EditText
    private val light = 0xFFEAF7FF.toInt()
    private val cyan = 0xFF58D8ED.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 22, 18, 18); setBackgroundColor(0xFF07111F.toInt()) }
        root.addView(TextView(this).apply { text = "JARVIS 8.3 BETA\nMOBILE EDITION"; textSize = 25f; gravity = Gravity.CENTER; setTextColor(cyan) })
        status = TextView(this).apply { text = "Sistema listo · Cuántics"; gravity = Gravity.CENTER; setTextColor(0xFF9BB8CC.toInt()); setPadding(0,12,0,12) }
        root.addView(status)
        val modes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        modes.addView(btn("MODO ADULTO") { mode = "adult"; say("Modo adulto activado. ¿En qué puedo ayudarle, señor?") }, LinearLayout.LayoutParams(0,-2,1f))
        modes.addView(btn("MODO JUVENIL") { mode = "young"; say("¡Modo juvenil activado! ¿Qué hacemos ahora, Cuántics?") }, LinearLayout.LayoutParams(0,-2,1f))
        root.addView(modes)
        val scroll = ScrollView(this).apply { setBackgroundColor(0xFF102238.toInt()) }
        history = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(10,10,10,10) }
        scroll.addView(history)
        root.addView(scroll, LinearLayout.LayoutParams(-1,0,1f).apply { topMargin=14; bottomMargin=12 })
        command = EditText(this).apply { hint = "Escribe un comando..."; setTextColor(light); setHintTextColor(0xFF9BB8CC.toInt()); setSingleLine(true) }
        root.addView(command)
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(btn("ENVIAR") { val s=command.text.toString(); command.setText(""); process(s) }, LinearLayout.LayoutParams(0,-2,1f))
        actions.addView(btn("🎙 HABLAR") { listen() }, LinearLayout.LayoutParams(0,-2,1f))
        actions.addView(btn("DETENER") { tts?.stop(); status.text="Voz detenida" }, LinearLayout.LayoutParams(0,-2,1f))
        root.addView(actions)
        setContentView(root)
        line("JARVIS 8.3 BETA MOBILE iniciado.", false)
        say("Sistema en línea. ¿En qué puedo ayudarle?")
    }

    private fun btn(label:String, action:()->Unit) = Button(this).apply { text=label; textSize=11f; setTextColor(light); setBackgroundColor(0xFF16445A.toInt()); setOnClickListener { action() } }
    private fun line(s:String, user:Boolean) { history.addView(TextView(this).apply { text=(if(user) "TÚ: " else "JARVIS: ")+s; textSize=15f; setTextColor(light); setPadding(10,9,10,9); setBackgroundColor(if(user) 0xFF17435C.toInt() else 0xFF1A3047.toInt()) }, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=8 }) }
    private fun say(s:String) { line(s,false); tts?.speak(s,TextToSpeech.QUEUE_FLUSH,null,"jarvis"); status.text="Respuesta lista" }
    private fun clean(s:String)=Normalizer.normalize(s.lowercase(Locale.ROOT),Normalizer.Form.NFD).replace("\\p{Mn}+".toRegex(),"").trim()

    private fun process(raw:String) {
        if(raw.isBlank()) return
        line(raw,true); val q=clean(raw)
        when {
            q.contains("modo adulto") -> { mode="adult"; say("Modo adulto activado. A sus órdenes, señor.") }
            q.contains("modo juvenil") -> { mode="young"; say("Modo juvenil activado. ¡Qué onda, Cuántics!") }
            q.contains("que hora") || q=="hora" -> say("Son las "+SimpleDateFormat("h:mm a",Locale("es","MX")).format(Date()))
            q.contains("que fecha") || q.contains("que dia") || q=="fecha" -> say("Hoy es "+SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy",Locale("es","MX")).format(Date()))
            q.contains("chiste") -> say(listOf("¿Qué hace una abeja en el gimnasio? ¡Zum-ba!","¿Por qué estaba triste el libro de matemáticas? Porque tenía muchos problemas.","Hay 10 tipos de personas: las que entienden binario y las que no.").random())
            q.contains("quien te creo") || q.contains("quien es tu creador") -> say("Soy parte del proyecto Cuántics.")
            q.startsWith("busca ") || q.startsWith("buscar ") -> { val term=raw.substringAfter(' '); say("Buscando $term."); open("https://www.google.com/search?q="+android.net.Uri.encode(term)) }
            q.startsWith("reproduce ") || q.startsWith("pon musica") -> { val term=raw.substringAfter(' '); say("Buscando música: $term."); open("https://music.youtube.com/search?q="+android.net.Uri.encode(term)) }
            q.startsWith("abre ") || q.startsWith("abrir ") -> openApp(q)
            q.contains("cuanto es") || q.contains("calcula") || q.contains("resuelve") -> {
                val exp=q.replace("cuanto es","").replace("calcula","").replace("resuelve","").replace("multiplicado por","*").replace("por","*").replace("veces","*").replace("dividido entre","/").replace("entre","/").replace("mas","+").replace("menos","-")
                val result=runCatching { Calc(exp).parse() }.getOrNull()
                if(result!=null && result.isFinite()) say("El resultado es $result") else say("No pude interpretar la operación. Prueba: cuánto es 25 por 4.")
            }
            q.contains("ayuda") || q.contains("que puedes hacer") -> say("Puedo decir la hora y fecha, resolver operaciones básicas, buscar en internet, buscar música, abrir algunas aplicaciones, contar chistes y cambiar de personalidad.")
            q.contains("gracias") -> say(if(mode=="adult") "A sus órdenes, señor." else "¡Para eso estamos, Cuántics!")
            else -> say(if(mode=="adult") "Todavía no tengo esa respuesta configurada, señor. Diga ayuda para ver mis funciones." else "Esa todavía no me la sé, Cuántics. Di ayuda para ver mis funciones.")
        }
    }

    private fun openApp(q:String) {
        val apps=listOf(Triple("youtube","com.google.android.youtube","https://m.youtube.com"),Triple("spotify","com.spotify.music","https://open.spotify.com"),Triple("whatsapp","com.whatsapp","https://whatsapp.com"),Triple("discord","com.discord","https://discord.com/app"),Triple("tiktok","com.zhiliaoapp.musically","https://tiktok.com"),Triple("instagram","com.instagram.android","https://instagram.com"))
        val a=apps.firstOrNull { q.contains(it.first) }
        if(a==null){say("Aún no tengo configurada esa aplicación.");return}
        say("Abriendo ${a.first}.")
        val launch=packageManager.getLaunchIntentForPackage(a.second)
        if(launch!=null) startActivity(launch) else open(a.third)
    }
    private fun open(url:String) { runCatching { startActivity(Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url))) }.onFailure { status.text="No se pudo abrir el enlace" } }

    private fun listen() {
        if(!SpeechRecognizer.isRecognitionAvailable(this)){ status.text="Reconocimiento de voz no disponible en este teléfono"; return }
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){ requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),8); return }
        val recognizer=SpeechRecognizer.createSpeechRecognizer(this)
        recognizer.setRecognitionListener(object:android.speech.RecognitionListener {
            override fun onReadyForSpeech(p:Bundle?){status.text="Escuchando..."}
            override fun onBeginningOfSpeech(){}; override fun onRmsChanged(v:Float){}; override fun onBufferReceived(b:ByteArray?){}; override fun onEndOfSpeech(){status.text="Procesando..."}
            override fun onError(e:Int){status.text="No se entendió. Intenta otra vez."; recognizer.destroy()}
            override fun onResults(b:Bundle?){b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let{process(it)};recognizer.destroy()}
            override fun onPartialResults(b:Bundle?){}; override fun onEvent(t:Int,b:Bundle?){}
        })
        val intent=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply { putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); putExtra(RecognizerIntent.EXTRA_LANGUAGE,"es-MX"); putExtra(RecognizerIntent.EXTRA_PROMPT,"Habla con JARVIS") }
        recognizer.startListening(intent)
    }
    override fun onRequestPermissionsResult(r:Int,p:Array<out String>,g:IntArray){super.onRequestPermissionsResult(r,p,g);if(r==8&&g.firstOrNull()==PackageManager.PERMISSION_GRANTED)listen() else status.text="Permiso de micrófono denegado"}
    override fun onInit(result:Int){if(result==TextToSpeech.SUCCESS){val x=tts?.setLanguage(Locale("es","MX"));if(x==TextToSpeech.LANG_MISSING_DATA||x==TextToSpeech.LANG_NOT_SUPPORTED)tts?.setLanguage(Locale("es","ES"))}}
    override fun onDestroy(){tts?.stop();tts?.shutdown();super.onDestroy()}
}

private class Calc(private val s:String){private var p=0
 fun parse():Double{val v=expr();require(p==s.length);return v}
 private fun expr():Double{var v=term();while(p<s.length&&(s[p]=='+'||s[p]=='-')){val op=s[p++];val r=term();v=if(op=='+')v+r else v-r};return v}
 private fun term():Double{var v=factor();while(p<s.length&&(s[p]=='*'||s[p]=='/')){val op=s[p++];val r=factor();require(!(op=='/'&&r==0.0));v=if(op=='*')v*r else v/r};return v}
 private fun factor():Double{if(p<s.length&&(s[p]=='+'||s[p]=='-')){val sign=if(s[p++]=='-')-1.0 else 1.0;return sign*factor()};if(p<s.length&&s[p]=='('){p++;val v=expr();require(p<s.length&&s[p++]==')');return v};val start=p;while(p<s.length&&(s[p].isDigit()||s[p]=='.'))p++;require(start<p);return s.substring(start,p).toDouble()}
}
