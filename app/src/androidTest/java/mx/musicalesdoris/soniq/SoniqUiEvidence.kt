package mx.musicalesdoris.soniq

import android.graphics.Bitmap
import android.graphics.Rect
import android.os.ParcelFileDescriptor
import android.util.Log
import android.util.Xml
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import mx.musicalesdoris.soniq.platform.AppContainer
import org.junit.runner.notification.Failure
import org.junit.runner.notification.RunListener
import org.xmlpull.v1.XmlSerializer

internal object SoniqUiEvidence {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val automation get() = instrumentation.uiAutomation

    /** A system alert may own the focused window. Never interact with SONIQ through it. */
    fun appRoot(): AccessibilityNodeInfo? = automation.rootInActiveWindow?.takeIf {
        it.packageName?.toString() == instrumentation.targetContext.packageName
    }

    fun find(node: AccessibilityNodeInfo, predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        if (node.isVisibleToUser && predicate(node)) return node
        return (0 until node.childCount).firstNotNullOfOrNull { index ->
            node.getChild(index)?.let { find(it, predicate) }
        }
    }

    fun hasTag(node: AccessibilityNodeInfo, tag: String): Boolean =
        node.viewIdResourceName?.substringAfterLast('/') == tag

    fun hasDescription(node: AccessibilityNodeInfo, label: String): Boolean =
        find(node) { it.contentDescription?.toString() == label } != null

    fun capture(label: String, cause: Throwable) {
        val folder = instrumentation.targetContext.cacheDir.resolve("stage61b-failures")
        folder.mkdirs()
        val name = label.replace(Regex("[^A-Za-z0-9_.-]"), "_") + "-" + System.nanoTime()
        val screenshot = runCatching {
            automation.takeScreenshot()?.let { image ->
                try {
                    folder.resolve("$name.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
                } finally {
                    image.recycle()
                }
            }
        }
        val hierarchy = runCatching {
            folder.resolve("$name.xml").writer().use { writer ->
                val xml = Xml.newSerializer()
                xml.setOutput(writer)
                xml.startDocument("UTF-8", true)
                xml.startTag(null, "window")
                automation.rootInActiveWindow?.let { writeNode(xml, it) }
                xml.endTag(null, "window")
                xml.endDocument()
            }
        }
        val logs = runCatching {
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand("logcat -d -t 350")).use { input ->
                folder.resolve("$name.log").outputStream().use { input.copyTo(it) }
            }
        }
        folder.resolve("$name.txt").writeText(cause.stackTraceToString())
        listOf(screenshot, hierarchy, logs).forEach { attempt ->
            attempt.exceptionOrNull()?.let { Log.w("SoniqUiEvidence", "Could not capture $name", it) }
        }
    }

    private fun writeNode(xml: XmlSerializer, node: AccessibilityNodeInfo) {
        xml.startTag(null, "node")
        xml.attribute(null, "package", node.packageName?.toString().orEmpty())
        xml.attribute(null, "class", node.className?.toString().orEmpty())
        xml.attribute(null, "resource-id", node.viewIdResourceName.orEmpty())
        xml.attribute(null, "text", node.text?.toString().orEmpty())
        xml.attribute(null, "description", node.contentDescription?.toString().orEmpty())
        xml.attribute(null, "enabled", node.isEnabled.toString())
        xml.attribute(null, "visible", node.isVisibleToUser.toString())
        xml.attribute(null, "bounds", Rect().also(node::getBoundsInScreen).toShortString())
        (0 until node.childCount).forEach { index -> node.getChild(index)?.let { writeNode(xml, it) } }
        xml.endTag(null, "node")
    }
}

/** The playback/navigation fixture has already made the in-app permission decision. */
internal suspend fun prepareSoniqUiFixture() {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    AppContainer.from(context).preferences.markDeviceMusicPromptSeen()
}

internal inline fun <T> withSoniqActivity(block: (ActivityScenario<MainActivity>) -> T): T =
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
        try {
            block(scenario)
        } catch (failure: Throwable) {
            // Capture here while the failing Activity is still in the foreground.
            runCatching { SoniqUiEvidence.capture("active-activity", failure) }
            throw failure
        }
    }

/** Covers assertion failures outside ActivityScenario, including fixture and service tests. */
class SoniqFailureListener : RunListener() {
    override fun testFailure(failure: Failure) {
        runCatching { SoniqUiEvidence.capture(failure.description.displayName, failure.exception) }
    }
}
