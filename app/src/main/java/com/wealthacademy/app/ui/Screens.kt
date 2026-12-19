package com.wealthacademy.app.ui
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wealthacademy.app.data.*
import java.util.Calendar
import kotlin.math.pow

fun tabIcon(r: String): ImageVector = when (r) {
    "home" -> Icons.Default.Home; "courses" -> Icons.Default.School; "sim" -> Icons.Default.ShowChart
    "calc" -> Icons.Default.Calculate; else -> Icons.Default.SmartToy
}

@Composable fun Page(title: String, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall); content()
    }

@Composable fun NumField(label: String, v: String, set: (String) -> Unit) =
    OutlinedTextField(v, set, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())

@Composable fun WelcomeScreen() {
    var n by remember { mutableStateOf("") }
    Page("أكاديمية الثروة") {
        Text("منصة تعليمية لتعلّم الاستثمار وبناء الثروة. تعمل بالكامل على جهازك دون إنترنت.")
        OutlinedTextField(n, { n = it }, label = { Text("اسمك") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Button({ if (n.isNotBlank()) { Store.name = n.trim(); Store.save() } }, Modifier.fillMaxWidth()) { Text("ابدأ التعلم") }
        Text("المحتوى تعليمي فقط وليس توصية استثمارية.")
    }
}

@Composable fun HomeScreen() {
    val done = Store.done.size; val total = Content.totalLessons
    val level = when { done < 2 -> "مبتدئ"; done < 4 -> "متوسط"; done < 6 -> "متقدم"; else -> "محترف" }
    val badges = listOfNotNull(
        if (done >= 1) "🏅 أول درس" else null, if (Store.points >= 50) "🏅 50 نقطة" else null,
        if (done == total) "🏆 أكملت كل الدروس" else null, if (Store.step > 0) "📈 جرّبت المحاكاة" else null)
    val tip = Content.tips[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % Content.tips.size]
    Page("مرحباً ${Store.name} 👋") {
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("مستواك: $level")
            LinearProgressIndicator(progress = { done.toFloat() / total }, Modifier.fillMaxWidth())
            Text("الدروس المكتملة: $done من $total • النقاط: ${Store.points}")
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
            Text("تحدي اليوم", style = MaterialTheme.typography.titleMedium); Text(tip) } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
            Text("الإنجازات", style = MaterialTheme.typography.titleMedium)
            if (badges.isEmpty()) Text("أكمل درساً لتحصل على أول شارة") else badges.forEach { Text(it) } } }
        Text("المحتوى تعليمي وليس توصية استثمارية، ولا يوجد وعد بأرباح.")
    }
}

@Composable fun LessonScreen(l: Lesson, back: () -> Unit) {
    var sel by remember { mutableStateOf(-1) }
    Page(l.title) {
        Text(l.body)
        Text(l.quiz.q, style = MaterialTheme.typography.titleMedium)
        l.quiz.options.forEachIndexed { i, o ->
            OutlinedButton({ if (sel < 0) { sel = i; if (i == l.quiz.answer) Store.complete(l.id) } }, Modifier.fillMaxWidth()) { Text(o) }
        }
        if (sel >= 0) {
            Text(if (sel == l.quiz.answer) "✅ إجابة صحيحة (+10 نقاط عند أول نجاح)" else "❌ إجابة خاطئة")
            Text(l.quiz.why)
            if (sel != l.quiz.answer) Button({ sel = -1 }) { Text("إعادة الاختبار") }
        }
        TextButton(onClick = back) { Text("رجوع") }
    }
}

@Composable fun CoursesScreen() {
    var open by remember { mutableStateOf<Lesson?>(null) }
    val cur = open
    if (cur != null) { LessonScreen(cur) { open = null }; return }
    Page("الدورات") {
        Content.levels.forEach { lv ->
            Text("المستوى ${lv.level}: ${lv.title}", style = MaterialTheme.typography.titleMedium)
            lv.lessons.forEach { ls ->
                Card(Modifier.fillMaxWidth().clickable { open = ls }) {
                    Row(Modifier.padding(16.dp)) { Text(ls.title, Modifier.weight(1f)); Text(if (ls.id in Store.done) "✔" else "") }
                }
            }
        }
    }
}

@Composable fun LineChart(values: List<Double>, color: Color) {
    Canvas(Modifier.fillMaxWidth().height(120.dp)) {
        if (values.size < 2) return@Canvas
        val mn = values.min(); val mx = values.max(); val rng = if (mx - mn > 0) mx - mn else 1.0
        val path = Path()
        values.forEachIndexed { i, v ->
            val x = size.width * i / (values.size - 1)
            val y = (size.height.toDouble() * (1 - (v - mn) / rng)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(width = 4f))
    }
}

@Composable fun SimulatorScreen() {
    var msg by remember { mutableStateOf("") }
    val total = Store.total(); val pl = total - 10000.0
    Page("المحاكاة الاستثمارية") {
        Text("أسعار افتراضية مولّدة لأغراض التعليم، وليست أسعار سوق حقيقية. النتائج لا تضمن أرباحاً حقيقية.")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Content.scenarios.forEachIndexed { i, s ->
                FilterChip(Store.scenario == i, { Store.resetSim(i) }, label = { Text(s) })
            }
        }
        Text("الشهر ${Store.step} من ${Content.MAX_STEP}")
        Text("النقد: ${Store.fmt(Store.cash)} $")
        Text("إجمالي المحفظة: ${Store.fmt(total)} $")
        Text("الربح/الخسارة الافتراضية: ${if (pl >= 0) "+" else ""}${Store.fmt(pl)} $")
        LineChart(Store.hist, MaterialTheme.colorScheme.secondary)
        if (msg.isNotEmpty()) Text(msg)
        Content.assets.forEach { a ->
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                Text(a.name, style = MaterialTheme.typography.titleSmall)
                Text("السعر: ${Store.fmt(Store.price(a))} $ • تملك: ${Store.holdings[a.symbol] ?: 0}")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button({ msg = Store.buy(a) ?: "" }) { Text("شراء 1") }
                    OutlinedButton({ msg = Store.sell(a) ?: "" }) { Text("بيع 1") }
                }
            } }
        }
        Button({ Store.next() }, Modifier.fillMaxWidth(), enabled = Store.step < Content.MAX_STEP) { Text("الشهر التالي ⏭") }
        OutlinedButton({ Store.resetSim(Store.scenario); msg = "" }, Modifier.fillMaxWidth()) { Text("إعادة المحاكاة من البداية") }
        if (Store.log.isNotEmpty()) {
            Text("سجل العمليات", style = MaterialTheme.typography.titleMedium)
            Store.log.take(10).forEach { Text("• $it") }
        }
    }
}

@Composable fun CalculatorsScreen() {
    var kind by remember { mutableStateOf(0) }; var cur by remember { mutableStateOf("$") }
    var a by remember { mutableStateOf("10000") }; var b by remember { mutableStateOf("500") }
    var r by remember { mutableStateOf("7") }; var y by remember { mutableStateOf("10") }
    val A = a.toDoubleOrNull() ?: 0.0; val B = b.toDoubleOrNull() ?: 0.0; val R = (r.toDoubleOrNull() ?: 0.0) / 100
    val years = y.toIntOrNull() ?: 0; val n = years * 12; val rm = R / 12
    Page("حاسبات الثروة") {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("فائدة مركبة", "تضخم", "هدف ادخار").forEachIndexed { i, s -> FilterChip(kind == i, { kind = i }, label = { Text(s) }) }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("$", "ر.س", "د.إ", "ج.م", "€").forEach { c -> FilterChip(cur == c, { cur = c }, label = { Text(c) }) }
        }
        when (kind) {
            0 -> {
                NumField("المبلغ الابتدائي", a) { a = it }; NumField("الإيداع الشهري", b) { b = it }
                NumField("العائد السنوي المفترض %", r) { r = it }; NumField("المدة بالسنوات", y) { y = it }
                val fv = if (rm == 0.0) A + B * n else A * (1 + rm).pow(n) + B * (((1 + rm).pow(n) - 1) / rm)
                val inv = A + B * n
                Text("القيمة النهائية: ${Store.fmt(fv)} $cur"); Text("إجمالي المودَع: ${Store.fmt(inv)} $cur"); Text("الأرباح: ${Store.fmt(fv - inv)} $cur")
                Text("الافتراضات: عائد ثابت ورسملة شهرية، دون ضرائب أو رسوم أو تضخم. العائد الحقيقي غير مضمون.")
            }
            1 -> {
                NumField("المبلغ", a) { a = it }; NumField("معدل التضخم السنوي %", r) { r = it }; NumField("المدة بالسنوات", y) { y = it }
                Text("تكلفة سلعة ثمنها اليوم ${Store.fmt(A)} ستصبح: ${Store.fmt(A * (1 + R).pow(years))} $cur")
                Text("القوة الشرائية للمبلغ نفسه بعد المدة: ${Store.fmt(A / (1 + R).pow(years))} $cur")
                Text("الافتراضات: تضخم ثابت كل سنة.")
            }
            else -> {
                NumField("المبلغ المستهدف", a) { a = it }; NumField("العائد السنوي المفترض %", r) { r = it }; NumField("المدة بالسنوات", y) { y = it }
                val m = if (n == 0) 0.0 else if (rm == 0.0) A / n else A * rm / ((1 + rm).pow(n) - 1)
                Text("الادخار الشهري المطلوب: ${Store.fmt(m)} $cur")
                Text("الافتراضات: عائد ثابت ورسملة شهرية، دون ضرائب أو رسوم أو تضخم.")
            }
        }
    }
}

@Composable fun AiTutorScreen() {
    var q by remember { mutableStateOf("") }
    val res = Content.glossary.filter { q.isBlank() || it.key.contains(q.trim()) || it.value.contains(q.trim()) }
    Page("المعلم: قاموس المصطلحات") {
        Text("اكتب مصطلحاً مالياً لتجد شرحه. هذا شرح تعليمي وليس توصية استثمارية.")
        OutlinedTextField(q, { q = it }, label = { Text("ابحث عن مصطلح") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (res.isEmpty()) Text("لا توجد نتيجة. جرّب كلمة أخرى.")
        res.forEach { (k, v) -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
            Text(k, style = MaterialTheme.typography.titleMedium); Text(v) } } }
    }
}
