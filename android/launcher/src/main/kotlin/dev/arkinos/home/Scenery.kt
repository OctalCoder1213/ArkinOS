package dev.arkinos.home

import android.graphics.*
import kotlin.math.*
import java.util.Random

// Draw once at display size. Thumbnails reuse the same scene at lower resolution.
fun landscape(index: Int, width: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(width, width*9/16, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.scale(width/960f, width/960f)
    val palette = listOf(
        listOf("#15244A","#AC6879","#FFC284","#FFF3BF","#703F57","#32263F","#10162A"),
        listOf("#061735","#206B92","#6EDCDD","#DDFFFF","#286181","#113657","#07162C"),
        listOf("#241744","#9758AA","#FF99B1","#FFF1F8","#6D437F","#382859","#130F2C"),
        listOf("#034249","#61A29B","#FFE39F","#FFFACD","#417575","#184449","#071C28")
    )[index].map { Color.parseColor(it) }
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val random = Random(84L+index)
    val x = listOf(681f,577f,755f,637f)[index]
    val y = listOf(151f,117f,157f,138f)[index]
    p.shader = LinearGradient(0f,0f,0f,240f,intArrayOf(palette[0],palette[1],palette[2]),null,Shader.TileMode.CLAMP)
    canvas.drawPaint(p)
    p.shader = RadialGradient(x,y,230f,palette[2],palette[2] and 0xffffff,Shader.TileMode.CLAMP)
    canvas.drawPaint(p)
    p.shader = null
    p.color = Color.WHITE
    repeat(260) {
        p.alpha = random.nextInt(155)+30
        canvas.drawCircle(random.nextFloat()*960,random.nextFloat()*141,random.nextFloat()*.85f,p)
    }
    p.color = palette[3]
    canvas.drawCircle(x,y,listOf(48f,32f,73f,41f)[index],p)
    if(index==2) {
        canvas.save()
        canvas.rotate(-16f,x,y)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        canvas.drawOval(x-133,y-14,x+133,y+14,p)
        p.style = Paint.Style.FILL
        canvas.restore()
    }
    for(layer in 0..5) {
        val ridge = Path()
        ridge.moveTo(0f,540f)
        val phase = random.nextFloat()*9
        var jitter = 0f
        for(i in 0..960) {
            jitter = .94f*jitter + (random.nextFloat()-.5f)*3
            val h = 202+layer*24 + 23*sin(phase+i*.014f)+9*sin(i*.039f+phase)+jitter -
                abs(i-x)*.20f - max(0,i-765)*.25f
            ridge.lineTo(i.toFloat(),h)
            if(layer>=3 && random.nextFloat()<.39f) {
                val size = random.nextFloat()*(layer-2)*7
                ridge.lineTo(i+2f,h-size)
                ridge.lineTo(i+4f,h+2)
            }
        }
        ridge.lineTo(960f,540f)
        ridge.close()
        p.color = palette[4+layer/2]
        p.alpha = if(layer%2==0) 145 else 255
        canvas.drawPath(ridge,p)
    }
    return bitmap
}
