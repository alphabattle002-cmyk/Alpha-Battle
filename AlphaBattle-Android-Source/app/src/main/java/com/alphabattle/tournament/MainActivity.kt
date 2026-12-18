package com.alphabattle.tournament
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity: AppCompatActivity() {
 private val auth by lazy { FirebaseAuth.getInstance() }
 private val db by lazy { FirebaseFirestore.getInstance() }
 private lateinit var box: LinearLayout
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); home() }
 private fun page(title:String) {
  box=LinearLayout(this).apply { orientation=1; setPadding(22,28,22,20); setBackgroundColor(Color.rgb(12,12,12)) }
  box.addView(TextView(this).apply { text=title; textSize=28f; gravity=Gravity.CENTER; setTextColor(-1); setPadding(0,15,0,25) })
  setContentView(box)
 }
 private fun txt(s:String) { box.addView(TextView(this).apply { text=s; textSize=16f; setTextColor(-1); setPadding(4,12,4,12) }) }
 private fun btn(s:String, fn:()->Unit) { box.addView(Button(this).apply { text=s; setTextColor(-1); setBackgroundColor(Color.rgb(210,12,25)); setOnClickListener { fn() } }) }
 private fun input(s:String, pw:Boolean=false)=EditText(this).also { it.hint=s; it.setHintTextColor(-3355444); it.setTextColor(-1); if(pw) it.inputType=129; box.addView(it) }
 private fun msg(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
 private fun home() {
  page("ALPHA BATTLE"); txt("FREE FIRE  •  PUBG / BGMI"); txt("Premium tournament hub")
  btn("Login / Register") { login() }; btn("Refresh tournaments") { tournaments() }
  btn("My Wallet") { wallet() }; btn("Sign out") { auth.signOut(); home() }; tournaments()
 }
 private fun login() {
  page("PLAYER LOGIN"); val email=input("Email"); val pass=input("Password",true)
  btn("Create account") {
   val e=email.text.toString().trim(); val p=pass.text.toString()
   if(e.isBlank()||p.length<6){msg("Enter email and password (6+ characters)");return@btn}
   auth.createUserWithEmailAndPassword(e,p).addOnSuccessListener {
    db.collection("users").document(auth.currentUser!!.uid).set(mapOf("email" to e,"walletBalance" to 0,"role" to "player"))
    msg("Account created"); home()
   }.addOnFailureListener { msg(it.localizedMessage ?: "Registration failed") }
  }
  btn("Login") { auth.signInWithEmailAndPassword(email.text.toString().trim(),pass.text.toString()).addOnSuccessListener { home() }.addOnFailureListener { msg(it.localizedMessage ?: "Login failed") } }
  btn("Back") { home() }
 }
 private fun tournaments() {
  db.collection("tournaments").whereEqualTo("status","upcoming").limit(20).get().addOnSuccessListener { q ->
   if(q.isEmpty) txt("No upcoming tournaments published yet.")
   else q.documents.forEach { d ->
    txt("${d.getString("game") ?: "Game"} • ${d.getString("title") ?: d.id}\nEntry ₹${d.getLong("entryFee") ?: 0} | Prize ₹${d.getLong("prizePool") ?: 0}")
    if(auth.currentUser!=null) btn("Join ${d.getString("title") ?: "match"}") { join(d.id) }
   }
  }.addOnFailureListener { msg("Check Firestore setup and security rules") }
 }
 private fun join(id:String) {
  val uid=auth.currentUser?.uid ?: run { login(); return }
  val user=db.collection("users").document(uid)
  db.runTransaction { t ->
   val u=t.get(user); val bal=u.getLong("walletBalance") ?: 0L
   val match=db.collection("tournaments").document(id).collection("participants").document(uid)
   if(t.get(match).exists()) throw Exception("Already joined")
   val fee=t.get(db.collection("tournaments").document(id)).getLong("entryFee") ?: 0L
   if(bal<fee) throw Exception("Insufficient balance")
   t.update(user,"walletBalance",bal-fee); t.set(match,mapOf("uid" to uid,"joinedAt" to System.currentTimeMillis()))
  }.addOnSuccessListener { msg("Joined tournament") }.addOnFailureListener { msg(it.localizedMessage ?: "Join failed") }
 }
 private fun wallet() {
  page("MY WALLET"); val uid=auth.currentUser?.uid
  if(uid==null){txt("Please login first");btn("Login"){login()};return}
  db.collection("users").document(uid).get().addOnSuccessListener { txt("Balance: ₹${it.getLong("walletBalance") ?: 0}") }
  txt("Real-money deposits and withdrawals are disabled until verified payment processing and server-side approval are configured.")
  btn("Back"){home()}
 }
}
