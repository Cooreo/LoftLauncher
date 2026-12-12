package com.cooreo.loftlauncher

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.*
import org.junit.Test
import org.w3c.dom.Element

class LauncherContractTest {
    @Test fun exportedPortraitHomeSupportsPredictiveBack() {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/AndroidManifest.xml"))
        val app = doc.getElementsByTagName("application").item(0) as Element
        assertEquals("true", app.getAttribute("android:enableOnBackInvokedCallback"))
        val activity = app.getElementsByTagName("activity").item(0) as Element
        assertEquals("portrait", activity.getAttribute("android:screenOrientation"))
        assertEquals("true", activity.getAttribute("android:exported"))
        val categories = activity.getElementsByTagName("category")
        assertTrue((0 until categories.length).any {
            (categories.item(it) as Element).getAttribute("android:name") == "android.intent.category.HOME"
        })
    }
}
