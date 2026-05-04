package com.pos.ui.contextutils.printer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import com.pos.device.printer.PrintCanvas
import com.pos.device.printer.PrintTask
import com.pos.device.printer.Printer
import com.pos.device.printer.PrinterCallback
import com.pos.ui.R
import com.pos.ui.contextutils.Common.showShortToast
import com.pos.ui.contextutils.helper.showDLog
import com.pos.utils.PrinterStatus
import com.pos.utils.PrintInfo
import com.pos.utils.Utils.formatDate
import com.pos.utils.Utils.getMonth
import java.time.LocalDate


class MyPrinter(private val context: Context) {
    private var printer: Printer = Printer.getInstance()
    private var printTask: PrintTask = PrintTask().apply { gray = 120 }

    fun onPrintClick(info:Map<String, String>,checkedFees: Map<String, String>,status: (String) -> Unit) {
        showDLog("print:::  $info")
        showDLog("print:::  $checkedFees")
        val canvas = PrintCanvas()
        val paint = Paint()

        // Draw the Bongaon Municipality Logo at the top (centered)
        val iconSmc = BitmapFactory.decodeResource(context.resources, R.drawable.bongaon_municipalty)
        canvas.drawBitmap(iconSmc, paint)

        //Address
        setFontStyle(paint, 1, false)
        canvas.drawText(FontAlignment.alignCenterSize1("Bangaon,North Twenty Four Parganas"), paint)
        canvas.drawText(FontAlignment.alignCenterSize1("West Bengal 743235"), paint)

        canvas.drawText("                                        ", paint)

        canvas.drawText(FontAlignment.leftRightAlignment("DATE:" + info[PrintInfo.TRANSACTION_DATE], "TIME:" + info[PrintInfo.TRANSACTION_TIME]), paint)
        canvas.drawText(FontAlignment.leftRightAlignment("MID:" + info[PrintInfo.MID], "TID:" + info[PrintInfo.TID]), paint)
        canvas.drawText(FontAlignment.leftRightAlignment("RRN:" + info[PrintInfo.RRN],""), paint)
        canvas.drawText(FontAlignment.leftRightAlignment("TXN ID:" + info[PrintInfo.TRANSACTION_ID],""), paint)
        canvas.drawText(FontAlignment.leftRightAlignment("PAYMENT MODE:" + info[PrintInfo.PAYMENT_MODE],""), paint)

        printLine(paint, canvas)

        setFontStyle(paint, 2, true)
        canvas.drawText(FontAlignment.alignCenterSize2("Customer Information"), paint)

        canvas.drawText("                                        ", paint)


        setFontStyle(paint, 1, false)
        canvas.drawText(FontAlignment.leftRightAlignment("Name:", info[PrintInfo.NAME].toString()), paint)
        canvas.drawText(FontAlignment.leftRightAlignment("Address:", info[PrintInfo.LOCATION].toString()), paint)
        canvas.drawText(FontAlignment.leftRightAlignment("Ward No:", info[PrintInfo.WARD_NO].toString()), paint)
        canvas.drawText(FontAlignment.leftRightAlignment("Est Name:", info[PrintInfo.EST_NAME].toString()), paint)
        canvas.drawText(FontAlignment.leftRightAlignment("Est Type:", info[PrintInfo.EST_TYPE].toString()), paint)
        canvas.drawText(FontAlignment.leftRightAlignment("Mob No:", info[PrintInfo.MOB_NUM].toString()), paint)
        canvas.drawText(FontAlignment.leftRightAlignment("Enum No:", info[PrintInfo.ENU_NUM].toString()), paint)

        printLine(paint, canvas)

        setFontStyle(paint, 2, true)
        canvas.drawText(FontAlignment.alignCenterSize2("SWM User Charge"), paint)

        canvas.drawText("                                        ", paint)

        setFontStyle(paint, 1, false)
        checkedFees.entries.forEach {
            val month = it.key.split("T")[0].getMonth()
            val year = it.key.split("T")[1]
            canvas.drawText(FontAlignment.leftRightAlignment("$month $year", it.value), paint)
        }

        printLine(paint, canvas)

        setFontStyle(paint, 1, false)
        canvas.drawText(FontAlignment.leftRightAlignment("Total:", "₹"+info[PrintInfo.TOTAL]), paint)

        canvas.drawText("                                        ", paint)

        setFontStyle(paint, 1, false)
        canvas.drawText(FontAlignment.alignCenterSize1("Printed on: "+ LocalDate.now().formatDate()), paint)
        canvas.drawText(FontAlignment.alignCenterSize1("Helpline no: 9531600901"), paint)
        setFontStyle(paint, 2, false)
        canvas.drawText(FontAlignment.alignCenterSize2("***CUSTOMER COPY***"), paint)
        setFontStyle(paint, 1, false)
        canvas.drawText(FontAlignment.alignCenterSize1("Thank You"), paint)
        val printerStatus = printData(canvas) { status(it) }
        status(printerStatus)
    }

    private fun setFontStyle(paint: Paint, size: Int, isBold: Boolean) {
        if (isBold) {
            val monospaceBold = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            paint.typeface = monospaceBold
        } else {
            paint.typeface = Typeface.MONOSPACE
        }
        when (size) {
            0 -> {}
            1 -> paint.textSize = 16f
            2 -> paint.textSize = 22f
            3 -> paint.textSize = 30f
            4 -> paint.textSize = 14f
            5 -> paint.textSize = 18f
            6 -> paint.textSize = 19f
            else -> {}
        }
    }


    private fun printLine(paint: Paint, canvas: PrintCanvas) {
        val line = "--------------------------------------"
        setFontStyle(paint, 1, true)
        canvas.drawText(line, paint)
    }

    fun draw2PxPoint(bitmap: Bitmap): ByteArray {
        val height = bitmap.height
        val width = bitmap.width
        val square = height * width

        val pixels = IntArray(square)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        val data = ByteArray(square shr 3)
        var a = 0
        var b = 0
        val bits = byteArrayOf(0x80.toByte(), 0x40, 0x20, 0x10, 0x08, 0x04, 0x02, 0x01)
        for (i in 0..<square) {
            if (pixels[i] < -7829368) { //- 0x888888
                data[a] = (data[a].toInt() or bits[b].toInt()).toByte()
            }

            if (b == 7) {
                b = 0
                a++
            } else {
                b++
            }
        }
        return data
    }

    private fun printData(pCanvas: PrintCanvas, printStatus: (String) -> Unit): String {
        val status = when (printer.status) {
            Printer.PRINTER_OK -> {
                val result = draw2PxPoint(pCanvas.bitmap)

                printTask.setPrintBuffer(result)
                printer.startPrint(printTask, object : PrinterCallback {
                    override fun onResult(i: Int, printTask: PrintTask?) {
                        if (i == Printer.PRINTER_OK) {
                            context.showShortToast("Printed successfully")
                            printStatus(PrinterStatus.PRINTED_SUCCESSFULLY)
                        } else if (i == Printer.PRINTER_STATUS_PAPER_LACK) {
                            printStatus(PrinterStatus.PRINTER_PAPER_LACK)
                        }
                    }
                })
                PrinterStatus.PRINTER_PRINTING
            }

            Printer.PRINTER_STATUS_BUSY -> PrinterStatus.PRINTER_BUSY
            Printer.PRINTER_STATUS_PAPER_LACK -> PrinterStatus.PRINTER_PAPER_LACK
            Printer.PRINTER_STATUS_HIGHT_TEMP -> PrinterStatus.PRINTER_HIGH_TEMP
            Printer.PRINTER_STATUS_NO_BATTERY -> PrinterStatus.PRINTER_NO_BATTERY
            else -> {
                PrinterStatus.PRINTER_ERROR
            }
        }
        return status
    }
}