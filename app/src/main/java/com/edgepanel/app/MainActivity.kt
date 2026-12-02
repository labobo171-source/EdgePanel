package com.edgepanel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

private val Bg = Color(0xFF080D1B)
private val Panel = Color(0xFF121D32)
private val Cyan = Color(0xFF39D9FF)
private val Purple = Color(0xFF9875FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EdgePanelApp() }
    }
}

@Composable
private fun EdgePanelApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var token by remember { mutableStateOf(TokenVault.read(context) ?: "") }
    var accountId by remember { mutableStateOf("") }
    var workerUrl by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("برای شروع، توکن API کلادفلر را وارد و اعتبارسنجی کنید.") }
    var busy by remember { mutableStateOf(false) }
    var accounts by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Cyan, secondary = Purple, background = Bg, surface = Panel
    )) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF111D38), Bg)))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Cloud, null, tint = Cyan, modifier = Modifier.size(38.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("EdgePanel", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("BPB  •  EdgeTunnel  •  Cloudflare", color = Cyan, fontSize = 12.sp)
                }
            }

            InfoCard("اتصال امن Cloudflare", "برای EdgePanel توکن اختصاصی با دسترسی‌های موردنیاز Worker و KV بسازید.") {
                Button(
                    onClick = {
                        val tokenSetupUrl = "https://dash.cloudflare.com/profile/api-tokens?permissionGroupKeys=%5B%7B%22key%22%3A%22workers_scripts%22%2C%22type%22%3A%22edit%22%7D%2C%7B%22key%22%3A%22workers_kv_storage%22%2C%22type%22%3A%22edit%22%7D%2C%7B%22key%22%3A%22workers_routes%22%2C%22type%22%3A%22edit%22%7D%5D&accountId=%2A&zoneId=all&name=EdgePanel%20Cloudflare%20Token"
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(tokenSetupUrl)))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ساخت توکن Cloudflare") }
                Text(
                    "صفحه رسمی Cloudflare باز می‌شود و مجوزهای Worker و KV از قبل انتخاب شده‌اند. ساخت نهایی و نمایش توکن را باید خودتان در Cloudflare تأیید کنید؛ سپس آن را در کادر زیر وارد کنید.",
                    color = Color(0xFFFFD18A), fontSize = 12.sp
                )
                OutlinedTextField(
                    value = token, onValueChange = { token = it },
                    label = { Text("Cloudflare API Token") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Button(
                    onClick = {
                        if (token.isBlank()) { status = "ابتدا توکن را وارد کنید."; return@Button }
                        busy = true
                        status = "در حال اعتبارسنجی توکن و دریافت حساب‌ها..."
                        scope.launch {
                            val result = withContext(Dispatchers.IO) { CloudflareApi.verifyAndAccounts(token) }
                            busy = false
                            status = result.message
                            if (result.ok) {
                                TokenVault.save(context, token)
                                accounts = result.accounts
                                if (accountId.isBlank()) accountId = result.accounts.firstOrNull()?.first.orEmpty()
                            }
                        }
                    },
                    enabled = !busy, modifier = Modifier.fillMaxWidth()
                ) { Text(if (busy) "در حال بررسی..." else "اعتبارسنجی و دریافت حساب‌ها") }
                if (accounts.isNotEmpty()) {
                    Text("حساب‌های در دسترس", color = Color.White, fontWeight = FontWeight.SemiBold)
                    accounts.forEach { (id, name) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = accountId == id, onClick = { accountId = id })
                            Column {
                                Text(name, color = Color.White)
                                Text(id, color = Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            InfoCard("مدیریت نصب پنل‌ها", "هر پنل مستقل است. نصب نهایی باید پس از بررسی سازگاری نسخه و دسترسی‌های حساب انجام شود.") {
                OutlinedTextField(
                    value = accountId, onValueChange = { accountId = it },
                    label = { Text("Cloudflare Account ID") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                PanelAction("BPB Worker Panel", "نصب‌کننده رسمی BPB", "https://wizard.bpb-panel.workers.dev")
                PanelAction("EdgeTunnel", "نصب‌کننده مستقل EdgeTunnel", "https://edge-panel-wizard.soroush.my.id")
                Text("نصب‌کننده BPB رسمی است. نصب‌کننده EdgeTunnel در یک Pull Request ادغام‌نشده معرفی شده و ابزار مستقلی از نویسنده آن است؛ پیش از واردکردن توکن، دامنه و مجوزها را بررسی کنید.", color = Color(0xFFFFD18A), fontSize = 12.sp)
            }

            InfoCard("آزمایش سلامت Worker", "نشانی Worker مستقرشده را وارد کنید تا پاسخ HTTP بررسی شود.") {
                OutlinedTextField(
                    value = workerUrl, onValueChange = { workerUrl = it },
                    label = { Text("https://your-worker.workers.dev") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedButton(
                    onClick = {
                        busy = true
                        scope.launch {
                            status = withContext(Dispatchers.IO) { CloudflareApi.checkWorker(workerUrl) }
                            busy = false
                        }
                    },
                    enabled = !busy && workerUrl.startsWith("https://"),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("اجرای تست سلامت") }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Verified, null, tint = Cyan)
                Spacer(Modifier.width(8.dp))
                Text(status, color = Color.White, fontSize = 13.sp)
            }
            Text("نسخه اولیه 1.0.0 • نصب مستقیم و تعمیر خودکار در مراحل بعدی تکمیل می‌شود.", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
private fun InfoCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(subtitle, color = Color.LightGray, fontSize = 12.sp)
            content()
        }
    }
}

@Composable
private fun PanelAction(title: String, subtitle: String, url: String) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            context.startActivity(android.content.Intent(context, WizardActivity::class.java).putExtra("wizard_url", url))
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = Cyan)
            Text(subtitle, color = Color.LightGray, fontSize = 11.sp)
        }
    }
}

private data class VerifyResult(val ok: Boolean, val message: String, val accounts: List<Pair<String, String>> = emptyList())

private object CloudflareApi {
    private val client = OkHttpClient.Builder()
        .callTimeout(25, TimeUnit.SECONDS).build()

    fun verifyAndAccounts(token: String): VerifyResult {
        return try {
            val verify = Request.Builder().url("https://api.cloudflare.com/client/v4/user/tokens/verify")
                .header("Authorization", "Bearer $token").get().build()
            val verifyBody = client.newCall(verify).execute().use { response ->
                response.body?.string().orEmpty().also {
                    if (!response.isSuccessful) return VerifyResult(false, "اعتبارسنجی ناموفق بود: HTTP ${response.code}")
                }
            }
            val verifyJson = JSONObject(verifyBody)
            if (!verifyJson.optBoolean("success")) return VerifyResult(false, "توکن Cloudflare معتبر نیست.")
            val req = Request.Builder().url("https://api.cloudflare.com/client/v4/accounts?per_page=50")
                .header("Authorization", "Bearer $token").get().build()
            val body = client.newCall(req).execute().use { response ->
                if (!response.isSuccessful) return VerifyResult(false, "توکن معتبر است، اما دریافت حساب‌ها ناموفق بود: HTTP ${response.code}")
                response.body?.string().orEmpty()
            }
            val arr = JSONObject(body).optJSONArray("result")
            val list = buildList {
                if (arr != null) for (i in 0 until arr.length()) {
                    val item = arr.getJSONObject(i)
                    add(item.optString("id") to item.optString("name", "Cloudflare Account"))
                }
            }
            VerifyResult(true, if (list.isEmpty()) "توکن معتبر است؛ حسابی برای این توکن پیدا نشد." else "اتصال موفق؛ ${list.size} حساب دریافت شد.", list)
        } catch (e: Exception) {
            VerifyResult(false, "خطا در اتصال: ${e.message ?: "نامشخص"}")
        }
    }

    fun checkWorker(value: String): String {
        return try {
            val url = URL(value)
            if (url.protocol != "https") return "فقط نشانی HTTPS پذیرفته می‌شود."
            val connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000
                readTimeout = 10000
                requestMethod = "GET"
            }
            val code = connection.responseCode
            connection.disconnect()
            "پاسخ Worker دریافت شد: HTTP $code"
        } catch (e: Exception) {
            "تست ناموفق: ${e.message ?: "خطای شبکه"}"
        }
    }
}

private object TokenVault {
    private const val PREFS = "edgepanel_secure"
    private const val KEY_ALIAS = "edgepanel_token_key"

    fun save(context: android.content.Context, value: String) {
        try {
            val keyStore = java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val key = if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.getKey(KEY_ALIAS, null) as java.security.Key
            } else {
                val generator = javax.crypto.KeyGenerator.getInstance("AES", "AndroidKeyStore")
                generator.init(android.security.keystore.KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or android.security.keystore.KeyProperties.PURPOSE_DECRYPT
                ).setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build())
                generator.generateKey()
            }
            val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, key)
            val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
            val packed = cipher.iv + encrypted
            context.getSharedPreferences(PREFS, 0).edit()
                .putString("token", android.util.Base64.encodeToString(packed, android.util.Base64.NO_WRAP)).apply()
        } catch (_: Exception) { }
    }

    fun read(context: android.content.Context): String? {
        return try {
            val encoded = context.getSharedPreferences(PREFS, 0).getString("token", null) ?: return null
            val packed = android.util.Base64.decode(encoded, android.util.Base64.NO_WRAP)
            val iv = packed.copyOfRange(0, 12)
            val data = packed.copyOfRange(12, packed.size)
            val keyStore = java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val key = keyStore.getKey(KEY_ALIAS, null) as java.security.Key
            val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(javax.crypto.Cipher.DECRYPT_MODE, key, javax.crypto.spec.GCMParameterSpec(128, iv))
            String(cipher.doFinal(data), Charsets.UTF_8)
        } catch (_: Exception) { null }
    }
}
