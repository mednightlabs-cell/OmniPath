package com.omnipath.app.ui

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.SystemClock
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import kotlinx.coroutines.CompletableDeferred
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Animated Omni Path splash (native port of OmniPath_LoadingScreen_SpeedControl.html).
 * Fins grow from the hub while the emblem turns, the outer arcs and compass pin appear, then the title letters
 * fade in. A touch-reactive dot grid sits behind. The motion speed is fixed at [SPEED] and the splash has no
 * buttons (theme toggle, replay and speed dial were removed). [finished] completes when the sequence ends.
 */
internal class OmniSplashView(context: Context, private val darkTheme: Boolean) : View(context) {

    companion object {
        const val SPEED = 1.5f
        private const val TITLE = "Omni path"
        private const val SUBTITLE = "Everything is connected"

        // Emblem geometry in the source image's coordinate space (viewBox 95 595 510 510, hub at 345,846).
        private const val VB_X = 95f
        private const val VB_Y = 595f
        private const val VB_SIZE = 510f
        private const val HUB_X = 345f
        private const val HUB_Y = 846f

        // Sequence timing in ms at 1.0× (divided by SPEED at run time through the elapsed accumulator).
        private const val PRE = 550f
        private const val FIRST = 1250f
        private const val SECOND = 1250f
        private const val FINAL = 1350f

    private const val FIN_TOP =
        "M 352,782 356,783 358,785 358,786 369,789 375,792 388,802 404,786 399,786 398,785 390,785 389,784 380,784 379,783 Z M 333,618 333,620 326,634 325,639 323,642 323,644 319,652 318,657 316,660 316,662 315,663 315,665 314,666 314,668 311,675 311,678 310,679 310,681 309,682 309,684 306,691 306,694 304,698 303,705 300,712 300,715 299,716 299,719 298,720 298,723 297,724 297,727 296,728 296,731 295,732 295,735 294,736 294,740 293,741 293,745 292,746 292,751 291,752 291,756 290,757 290,762 289,763 289,767 288,768 287,780 286,781 286,787 301,802 302,802 315,792 321,789 323,789 330,786 337,785 338,784 331,778 331,777 327,772 325,768 324,763 323,762 322,751 321,750 321,745 324,742 327,741 329,739 336,735 336,734 332,733 329,731 327,731 323,729 321,727 321,725 322,724 322,704 323,703 324,679 325,678 325,671 326,670 327,654 328,653 328,647 329,646 329,641 330,640 330,635 331,634 331,629 332,628 Z"
    private const val FIN_RIGHT =
        "M 409,854 404,862 402,870 399,876 389,889 404,904 405,903 405,896 406,895 407,875 408,874 408,856 Z M 389,802 389,803 399,816 402,822 402,824 405,831 406,838 407,839 409,835 413,831 426,824 434,823 435,822 443,822 444,821 446,821 448,823 453,833 456,837 460,829 460,827 464,821 465,822 483,822 484,823 496,823 497,824 517,825 518,826 524,826 525,827 531,827 532,828 539,828 540,829 546,829 547,830 560,831 561,832 565,832 566,833 570,833 571,834 573,834 570,832 568,832 563,829 561,829 558,827 556,827 553,825 551,825 543,821 529,817 526,815 524,815 523,814 521,814 520,813 518,813 517,812 515,812 514,811 512,811 505,808 502,808 501,807 499,807 495,805 492,805 491,804 488,804 484,802 480,802 476,800 473,800 472,799 469,799 468,798 465,798 464,797 461,797 460,796 456,796 455,795 452,795 451,794 448,794 447,793 438,792 437,791 432,791 431,790 426,790 425,789 420,789 419,788 414,788 413,787 408,787 407,786 405,786 Z"
    private const val FIN_BOTTOM =
        "M 389,890 388,890 375,900 369,903 367,903 360,906 353,907 353,908 354,908 361,915 366,925 367,931 368,932 368,937 369,938 369,947 354,956 359,959 361,959 367,962 369,964 369,975 368,976 368,992 367,993 367,1002 366,1003 366,1013 365,1014 365,1021 364,1022 364,1029 363,1030 363,1037 362,1038 362,1044 361,1045 361,1051 360,1052 360,1058 359,1059 358,1072 359,1068 361,1065 361,1063 363,1060 363,1058 366,1053 366,1051 370,1043 370,1041 371,1040 373,1032 375,1029 375,1027 376,1026 376,1024 379,1017 379,1014 381,1011 382,1005 383,1004 383,1002 386,995 386,992 387,991 387,988 388,987 388,984 389,983 389,980 390,979 392,968 394,964 394,960 395,959 395,956 396,955 396,951 397,950 397,947 398,946 398,941 399,940 399,936 400,935 400,930 401,929 401,925 402,924 403,912 404,911 404,905 Z M 287,905 291,905 292,906 299,906 300,907 308,907 309,908 338,909 336,909 332,906 321,903 315,900 302,890 Z"
    private const val FIN_LEFT =
        "M 301,890 301,889 291,876 288,870 288,868 285,861 285,858 284,857 284,852 274,862 266,866 263,866 262,867 259,867 258,868 254,868 253,869 243,869 240,863 238,861 235,854 234,854 232,858 232,860 229,865 229,867 227,869 210,869 209,868 197,868 196,867 174,866 173,865 166,865 165,864 150,863 149,862 143,862 142,861 137,861 136,860 131,860 130,859 126,859 125,858 120,858 119,857 116,857 122,860 124,860 127,862 129,862 134,865 136,865 142,868 144,868 147,870 152,871 155,873 157,873 158,874 160,874 161,875 163,875 164,876 166,876 167,877 169,877 170,878 172,878 173,879 175,879 176,880 178,880 185,883 188,883 189,884 191,884 195,886 198,886 202,888 213,890 217,892 220,892 221,893 224,893 225,894 228,894 229,895 233,895 234,896 237,896 238,897 247,898 248,899 251,899 252,900 257,900 258,901 263,901 264,902 269,902 270,903 275,903 276,904 282,904 283,905 286,905 Z M 286,788 285,789 284,805 283,806 283,818 282,819 282,833 281,834 281,837 283,833 286,830 288,822 291,816 301,803 Z"
    private const val CORE =
        "M 340,804 352,804 353,805 356,805 357,806 359,806 360,807 362,807 363,808 364,808 366,810 367,810 369,812 370,812 379,821 379,822 380,823 380,824 381,825 381,826 382,827 382,828 385,833 385,836 386,837 386,854 385,855 385,858 384,859 384,861 383,862 382,865 378,870 378,871 371,878 370,878 367,881 366,881 361,884 359,884 358,885 356,885 355,886 351,886 350,887 340,887 339,886 335,886 334,885 332,885 331,884 329,884 328,883 325,882 323,880 322,880 319,877 318,877 317,876 317,875 316,875 314,873 314,872 311,869 311,868 309,866 309,865 307,862 307,860 306,859 306,857 305,856 305,852 304,851 304,839 305,838 305,834 306,833 306,831 307,830 307,829 308,828 309,825 311,823 311,822 313,820 313,819 318,814 319,814 322,811 323,811 325,809 326,809 331,806 333,806 334,805 339,805 Z M 334,783 333,784 330,784 329,785 326,785 325,786 323,786 320,788 318,788 317,789 316,789 314,791 313,791 312,792 311,792 309,794 308,794 305,797 304,797 296,805 296,806 293,809 293,810 291,812 290,815 288,817 288,818 287,819 287,821 285,824 285,826 284,827 284,830 283,831 283,834 282,835 282,836 283,833 285,831 286,832 286,837 285,838 285,847 287,844 288,844 289,845 289,849 290,850 290,856 291,857 291,860 292,861 292,864 293,865 293,866 296,871 296,873 298,875 298,876 300,878 300,879 313,892 314,892 317,895 316,896 313,895 311,893 310,893 308,891 307,891 301,885 300,885 299,884 299,883 294,878 294,877 292,875 291,872 289,870 289,868 287,865 287,863 286,862 286,860 285,859 285,856 284,855 284,852 282,854 282,857 283,858 283,861 284,862 284,865 285,866 285,868 287,871 287,873 288,874 288,875 290,877 290,878 291,879 291,880 293,882 293,883 296,886 296,887 304,895 305,895 308,898 309,898 311,900 314,901 316,903 317,903 318,904 320,904 323,906 325,906 326,907 329,907 330,908 333,908 334,909 338,909 336,909 335,908 334,908 332,906 333,905 336,905 337,906 348,906 346,904 345,904 344,903 344,902 345,901 353,901 354,900 358,900 359,899 362,899 363,898 365,898 366,897 367,897 368,896 369,896 370,895 371,895 372,894 375,893 377,891 378,891 381,888 382,888 390,880 390,879 394,875 395,876 394,879 391,882 391,883 385,889 385,890 384,891 383,891 383,892 382,893 381,893 378,896 377,896 372,900 371,900 366,903 364,903 363,904 361,904 360,905 358,905 357,906 355,906 354,907 353,907 353,908 356,909 357,908 360,908 361,907 364,907 365,906 367,906 370,904 372,904 373,903 374,903 376,901 377,901 378,900 379,900 381,898 382,898 385,895 386,895 394,887 394,886 397,883 397,882 399,880 400,877 402,875 402,874 403,873 403,871 405,868 405,866 406,865 406,862 407,861 407,858 408,857 408,855 407,858 405,860 404,859 404,854 405,853 405,844 402,847 401,846 401,843 400,842 400,835 399,834 399,831 398,830 398,828 397,827 397,825 396,824 396,823 395,822 395,821 394,820 394,819 393,818 392,815 390,813 390,812 387,809 387,808 380,801 379,801 375,797 376,796 379,797 381,799 382,799 385,802 386,802 392,808 392,809 397,814 398,817 400,819 400,820 402,823 402,825 403,826 403,827 404,828 404,830 405,831 405,834 406,835 406,838 407,839 407,838 408,837 408,835 407,834 407,831 406,830 406,827 405,826 405,824 403,821 403,819 402,818 402,817 400,815 400,814 399,813 399,812 397,810 397,809 394,806 394,805 386,797 385,797 382,794 381,794 379,792 376,791 374,789 373,789 372,788 370,788 367,786 365,786 364,785 361,785 360,784 357,784 356,783 354,783 356,783 358,785 358,786 357,787 355,787 354,786 344,786 343,785 342,785 343,786 344,786 346,788 346,789 345,790 340,790 339,791 333,791 332,792 329,792 328,793 326,793 325,794 324,794 323,795 322,795 321,796 320,796 319,797 318,797 317,798 314,799 312,801 311,801 307,805 306,805 303,808 303,809 297,815 296,814 296,813 297,812 297,811 299,809 299,808 312,795 313,795 315,793 316,793 318,791 319,791 322,789 324,789 325,788 326,788 327,787 329,787 330,786 333,786 334,785 337,785 338,784 337,783 Z"
    private const val ARC_0 =
        "M 380,667 380,670 379,671 379,675 378,676 378,679 377,680 378,681 380,681 382,682 384,684 384,687 385,688 385,691 386,692 386,696 395,686 399,686 402,688 404,688 410,691 412,691 430,700 432,702 438,705 441,708 445,710 448,713 449,713 455,719 456,719 476,739 476,740 480,744 480,745 482,747 482,748 490,759 492,764 494,766 500,778 500,780 502,783 502,785 503,786 503,788 504,789 504,791 505,792 505,794 506,795 506,797 507,798 507,800 508,801 508,803 509,805 511,805 512,804 516,804 517,803 521,803 523,802 522,801 522,798 520,794 520,791 519,790 519,788 518,787 518,785 517,784 516,779 514,776 514,774 505,756 503,754 501,749 499,747 499,746 497,744 495,740 489,733 489,732 484,727 484,726 466,708 465,708 460,703 459,703 456,700 455,700 452,697 451,697 445,692 440,690 438,688 433,686 431,684 423,680 421,680 416,677 414,677 411,675 409,675 408,674 406,674 405,673 403,673 402,672 400,672 396,670 393,670 392,669 389,669 388,668 385,668 384,667 Z"
    private const val ARC_1 =
        "M 301,668 300,669 298,669 297,670 294,670 293,671 291,671 290,672 288,672 287,673 285,673 284,674 279,675 276,677 274,677 269,680 267,680 259,684 254,688 249,690 247,692 246,692 244,694 243,694 241,696 240,696 238,698 234,700 230,704 229,704 223,710 222,710 208,724 208,725 198,736 198,737 190,748 189,751 187,753 186,756 184,758 179,768 179,770 175,777 174,782 172,785 172,787 170,791 170,794 168,798 168,802 167,803 167,806 166,807 166,810 167,811 172,811 173,812 180,812 181,810 181,808 184,806 187,806 188,805 191,805 192,804 194,804 194,803 193,803 184,795 185,794 185,791 188,785 188,783 191,778 191,776 196,766 198,764 199,761 201,759 202,756 204,754 206,750 209,747 209,746 212,743 212,742 215,739 215,738 236,717 237,717 241,713 245,711 248,708 249,708 257,702 283,689 285,689 286,688 288,688 289,687 291,687 292,686 294,686 298,684 301,684 302,683 304,683 304,679 303,678 303,674 302,673 302,670 Z"
    private const val ARC_2 =
        "M 523,880 520,880 519,879 515,879 514,878 511,878 510,880 510,882 508,884 506,884 505,885 502,885 501,886 498,886 496,887 506,896 505,897 505,900 503,903 502,908 499,913 499,915 494,925 492,927 490,932 488,934 488,935 486,937 486,938 484,940 484,941 482,943 480,947 475,952 475,953 454,974 453,974 448,979 447,979 444,982 443,982 441,984 437,986 434,989 429,991 427,993 413,1000 411,1000 403,1004 401,1004 400,1005 398,1005 397,1006 395,1006 394,1007 391,1007 390,1008 388,1008 386,1009 387,1011 387,1015 388,1016 388,1021 389,1023 391,1022 394,1022 395,1021 398,1021 402,1019 404,1019 407,1017 409,1017 412,1015 414,1015 417,1013 419,1013 424,1010 426,1010 428,1008 437,1004 439,1002 440,1002 442,1000 443,1000 445,998 446,998 448,996 449,996 451,994 455,992 459,988 460,988 464,984 465,984 482,967 482,966 488,960 488,959 491,956 491,955 495,951 495,950 501,942 503,937 505,935 514,917 514,915 516,912 516,910 517,909 517,907 518,906 518,904 519,903 519,901 521,897 521,894 523,890 523,886 524,885 524,881 Z"
    private const val ARC_3 =
        "M 167,888 168,890 168,892 169,893 169,896 170,897 170,899 171,900 171,902 173,906 173,908 175,911 175,913 177,916 177,918 180,923 180,925 182,927 187,938 189,940 190,943 192,945 194,949 197,952 199,956 205,962 205,963 211,969 211,970 221,980 222,980 234,991 235,991 237,993 241,995 244,998 250,1001 255,1005 271,1013 273,1013 276,1015 281,1016 284,1018 286,1018 287,1019 289,1019 290,1020 292,1020 296,1022 300,1022 304,1024 308,1024 310,1025 310,1022 311,1021 311,1017 312,1016 312,1011 311,1010 309,1010 307,1008 307,1006 306,1005 306,1002 305,1001 305,998 304,996 295,1006 293,1006 292,1005 287,1004 282,1001 280,1001 277,999 275,999 267,995 265,993 260,991 255,987 249,984 245,980 244,980 240,976 239,976 233,970 232,970 212,949 212,948 210,946 210,945 208,943 208,942 200,931 199,928 197,926 189,910 189,908 188,907 188,905 187,904 187,902 186,901 186,899 185,898 185,896 184,895 184,893 182,889 182,886 178,886 177,887 171,887 170,888 Z"
    private const val PIN =
        "M 362,828 360,830 359,830 356,833 355,833 350,838 349,838 339,848 339,849 335,853 335,854 331,858 331,859 328,862 328,863 327,864 328,863 329,863 333,859 334,859 338,855 339,855 344,850 345,850 349,846 349,845 353,841 353,840 355,838 355,837 359,833 359,832 362,829 Z"

    }

    /** Completes once the final state is reached. */
    val finished = CompletableDeferred<Unit>()

    // ───────── Theme colours (same values as the HTML dark/light themes) ─────────
    private val bgColor = if (darkTheme) Color.parseColor("#102422") else Color.parseColor("#F5F8F7")
    private val emblemColor = if (darkTheme) Color.parseColor("#E8F4F1") else Color.parseColor("#163331")
    private val titleColor = emblemColor
    private val subtitleColor = if (darkTheme) Color.parseColor("#A7C0BA") else Color.parseColor("#4E6863")
    private val statusColor = if (darkTheme) Color.argb(178, 232, 244, 241) else Color.argb(178, 22, 51, 49)
    private val dotBase = if (darkTheme) intArrayOf(167, 192, 186, 62) else intArrayOf(96, 117, 114, 66)
    private val dotActive = if (darkTheme) intArrayOf(232, 244, 241, 205) else intArrayOf(22, 51, 49, 196)
    private val titleGlow = if (darkTheme) Color.argb(64, 13, 148, 136) else Color.argb(46, 13, 148, 136)

    private val density = resources.displayMetrics.density
    private fun dp(v: Float) = v * density

    // ───────── Emblem paths ─────────
    private val finTop = parsePath(FIN_TOP)
    private val finRight = parsePath(FIN_RIGHT)
    private val finBottom = parsePath(FIN_BOTTOM)
    private val finLeft = parsePath(FIN_LEFT)
    private val core = parsePath(CORE).apply { fillType = Path.FillType.EVEN_ODD }
    private val arcs = listOf(ARC_0, ARC_1, ARC_2, ARC_3).map { parsePath(it) }
    private val pin = parsePath(PIN)

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = emblemColor }
    private val clipRect = RectF()
    private val clipCircle = Path()

    // ───────── Text ─────────
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        color = titleColor
    }
    private val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        color = subtitleColor
    }
    private val statusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        color = statusColor
        letterSpacing = 0.28f
    }

    // ───────── Dot grid ─────────
    private class Dot(val x: Float, val y: Float) { var scale = 1f; var influence = 0f }
    private class Touch(val x: Float, val y: Float, val time: Long)
    private var dots: Array<Dot> = emptyArray()
    private var activePoints = ArrayList<Touch>()
    private var swipeWake = ArrayList<Touch>()
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // ───────── Animation state ─────────
    private var elapsed = 0f
    private var lastFrameNanos = 0L
    private var running = false
    private var assemblyAngle = 0f
    private var topFin = 0f      // growth of the top fin (0..1)
    private var bottomFin = 0f
    private var rightFin = 0f
    private var leftFin = 0f
    private var arcRadius = 0f
    private var pinProgress = 0f
    private var letterProgress = 0f
    private var statusText = "Initializing Core"

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            if (finished.isCompleted) return   // sequence done: no reason to keep redrawing at 60 fps
            if (lastFrameNanos != 0L) {
                val delta = ((frameTimeNanos - lastFrameNanos) / 1_000_000f).coerceIn(0f, 64f)
                advance(delta * SPEED)
            }
            lastFrameNanos = frameTimeNanos
            invalidate()
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    init {
        setBackgroundColor(bgColor)
        isClickable = false
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        running = true
        lastFrameNanos = 0L
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    override fun onDetachedFromWindow() {
        running = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        buildDots(w, h)
    }

    private fun buildDots(w: Int, h: Int) {
        val spacing = dp(23f)
        val cols = kotlin.math.ceil(w / spacing).toInt() + 1
        val rows = kotlin.math.ceil(h / spacing).toInt() + 1
        val offX = (w - (cols - 1) * spacing) / 2f
        val offY = (h - (rows - 1) * spacing) / 2f
        dots = Array(cols * rows) { i -> Dot(offX + (i % cols) * spacing, offY + (i / cols) * spacing) }
    }

    // ───────── Sequence ─────────
    private fun easeInOutCubic(t: Float): Float = if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).pow(3) / 2f
    private fun easeOutBack(t: Float): Float {
        val c1 = 1.70158f
        val c3 = c1 + 1f
        return 1f + c3 * (t - 1f).pow(3) + c1 * (t - 1f).pow(2)
    }

    private fun advance(deltaMs: Float) {
        elapsed += deltaMs
        val t1 = PRE + FIRST
        val t2 = t1 + SECOND
        val t3 = t2 + FINAL
        when {
            elapsed < PRE -> statusText = "Core Standby"
            elapsed < t1 -> {
                val e = easeInOutCubic((elapsed - PRE) / FIRST)
                topFin = e; bottomFin = e
                assemblyAngle = -90f * e
                statusText = "First pair · assembling"
            }
            elapsed < t2 -> {
                val e = easeInOutCubic((elapsed - t1) / SECOND)
                topFin = 1f; bottomFin = 1f
                rightFin = e; leftFin = e
                assemblyAngle = -90f - 90f * e
                statusText = "Second pair · assembling"
            }
            elapsed < t3 -> {
                val p = (elapsed - t2) / FINAL
                val e = easeInOutCubic(p)
                topFin = 1f; bottomFin = 1f; rightFin = 1f; leftFin = 1f
                assemblyAngle = -180f - 180f * e
                arcRadius = 250f * e
                pinProgress = e
                letterProgress = p
                statusText = "Final rotation · Loading Omni path"
            }
            else -> {
                topFin = 1f; bottomFin = 1f; rightFin = 1f; leftFin = 1f
                assemblyAngle = -360f
                arcRadius = 260f
                pinProgress = 1f
                letterProgress = 1f
                statusText = "System Ready"
                finished.complete(Unit)
            }
        }
    }

    // ───────── Touch (dot grid reacts; one tap skips the rest of the sequence) ─────────
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val now = SystemClock.uptimeMillis()
        for (i in 0 until event.pointerCount) record(event.getX(i), event.getY(i), now)
        for (h in 0 until event.historySize) {
            for (i in 0 until event.pointerCount) record(event.getHistoricalX(i, h), event.getHistoricalY(i, h), now)
        }
        if (event.actionMasked == MotionEvent.ACTION_UP) skip()
        return true
    }

    /** Jumps the sequence to its final state so the app opens immediately; data loading is unaffected. */
    fun skip() {
        if (finished.isCompleted) return
        elapsed = PRE + FIRST + SECOND + FINAL
        advance(0f)
        invalidate()
    }

    private fun record(x: Float, y: Float, now: Long) {
        val p = Touch(x, y, now)
        activePoints.add(p)
        swipeWake.add(p)
        if (swipeWake.size > 28) swipeWake.removeAt(0)
    }

    // ───────── Drawing ─────────
    override fun onDraw(canvas: Canvas) {
        drawDots(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        // Layout (mirrors the HTML: emblem, brand block, status line, centred vertically)
        val compact = h < dp(620f)
        val size = if (compact) min(min(w * 0.58f, h * 0.39f), dp(280f)) else min(min(w * 0.76f, h * 0.42f), dp(360f))
        val titleSize = (if (compact) min(max(dp(28f), w * 0.06f), dp(40f)) else min(max(dp(34f), w * 0.08f), dp(52f)))
        val subSize = (if (compact) min(max(dp(14f), w * 0.03f), dp(19f)) else min(max(dp(16f), w * 0.04f), dp(26f)))
        titlePaint.textSize = titleSize
        subtitlePaint.textSize = subSize
        statusPaint.textSize = dp(11f)
        val titleLine = titleSize * 1.15f
        val subLine = subSize * 1.3f
        val brandH = max(titleLine + dp(4f) + subLine, if (compact) dp(88f) else dp(116f))
        val gapBrand = if (compact) -dp(4f) else -dp(12f)
        val gapStatus = if (compact) dp(7f) else dp(14f)
        val statusH = dp(14f)
        val total = size + gapBrand + brandH + gapStatus + statusH
        val top = (h - total) / 2f
        val left = (w - size) / 2f

        // Emblem
        val scale = size / VB_SIZE
        canvas.save()
        canvas.translate(left, top)
        canvas.scale(scale, scale)
        canvas.translate(-VB_X, -VB_Y)
        canvas.rotate(assemblyAngle, HUB_X, HUB_Y)
        // Fins grow out of the hub: clip windows in the source coordinates (same rectangles as the HTML clipPaths).
        drawFin(canvas, finTop, 250f, 846f - 246f * topFin, 450f, 846f)
        drawFin(canvas, finBottom, 250f, 846f, 450f, 846f + 264f * bottomFin)
        drawFin(canvas, finRight, 345f, 750f, 345f + 250f * rightFin, 950f)
        drawFin(canvas, finLeft, 345f - 250f * leftFin, 750f, 345f, 950f)
        canvas.drawPath(core, fill)
        if (arcRadius > 0f) {
            canvas.save()
            clipCircle.reset()
            clipCircle.addCircle(HUB_X, HUB_Y, arcRadius, Path.Direction.CW)
            canvas.clipPath(clipCircle)
            arcs.forEach { canvas.drawPath(it, fill) }
            canvas.restore()
        }
        if (pinProgress > 0f) {
            fill.alpha = (min(1f, pinProgress * 1.4f) * 255).toInt()
            canvas.save()
            canvas.translate(HUB_X, HUB_Y)
            canvas.rotate(90f * (1f - pinProgress))
            canvas.scale(pinProgress, pinProgress)
            canvas.translate(-HUB_X, -HUB_Y)
            canvas.drawPath(pin, fill)
            canvas.restore()
            fill.alpha = 255
        }
        canvas.restore()

        // Brand block
        val brandTop = top + size + gapBrand
        val titleBase = brandTop + titleSize * 0.95f
        val subBase = brandTop + titleLine + dp(4f) + subSize * 0.98f
        val total32 = TITLE.length + SUBTITLE.length
        titlePaint.setShadowLayer(dp(14f), 0f, dp(2f), titleGlow)
        drawLetters(canvas, TITLE, titlePaint, w / 2f, titleBase, titleSize * 0.08f, 0, total32, w * 0.94f)
        titlePaint.clearShadowLayer()
        drawLetters(canvas, SUBTITLE, subtitlePaint, w / 2f, subBase, subSize * 0.14f, TITLE.length, total32, w * 0.94f)

        // Status line
        val statusUpper = statusText.uppercase()
        val sw = statusPaint.measureText(statusUpper)
        val maxW = w * 0.92f
        val sScale = if (sw > maxW) maxW / sw else 1f
        canvas.save()
        canvas.translate(w / 2f, top + total - statusH * 0.2f)
        canvas.scale(sScale, sScale)
        canvas.drawText(statusUpper, -sw / 2f, 0f, statusPaint)
        canvas.restore()
    }

    private fun drawFin(canvas: Canvas, path: Path, l: Float, t: Float, r: Float, b: Float) {
        if (r - l <= 0f || b - t <= 0f) return
        canvas.save()
        clipRect.set(l, t, r, b)
        canvas.clipRect(clipRect)
        canvas.drawPath(path, fill)
        canvas.restore()
    }

    /** Draws [text] centred with manual letter spacing so each glyph can fade and rise in turn. */
    private fun drawLetters(canvas: Canvas, text: String, paint: Paint, cx: Float, baseline: Float, spacing: Float, firstIndex: Int, totalLetters: Int, maxWidth: Float) {
        val chars = text.toCharArray()
        val spaceW = paint.textSize * 0.34f
        val widths = FloatArray(chars.size) { if (chars[it] == ' ') spaceW else paint.measureText(chars[it].toString()) }
        var totalW = widths.sum() + spacing * (chars.size - 1)
        val fit = if (totalW > maxWidth) maxWidth / totalW else 1f
        totalW *= fit
        var x = cx - totalW / 2f
        val win = 0.26f
        val step = (1f - win) / max(1, totalLetters - 1)
        val baseAlpha = Color.alpha(paint.color)
        for (i in chars.indices) {
            val gw = widths[i] * fit
            if (chars[i] != ' ') {
                val p = letterProgress
                val q = ((p - (firstIndex + i) * step) / win).coerceIn(0f, 1f)
                val alpha: Float
                val s: Float
                val ty: Float
                if (p >= 0.999f) { alpha = 1f; s = 1f; ty = 0f }
                else if (q <= 0f) { alpha = 0f; s = 0.84f; ty = dp(6f) }
                else {
                    val e = easeOutBack(q)
                    alpha = min(1f, q * 1.4f)
                    s = (0.84f + 0.16f * min(e, 1.08f))
                    ty = (1f - q) * dp(6f)
                }
                if (alpha > 0f) {
                    paint.alpha = (baseAlpha * alpha).toInt()
                    canvas.save()
                    canvas.translate(x + gw / 2f, baseline + ty)
                    canvas.scale(s * fit, s * fit)
                    canvas.drawText(chars[i].toString(), -widths[i] / 2f, 0f, paint)
                    canvas.restore()
                    paint.alpha = baseAlpha
                }
            }
            x += gw + spacing * fit
        }
    }

    private fun drawDots(canvas: Canvas) {
        val now = SystemClock.uptimeMillis()
        activePoints.removeAll { now - it.time >= 140 }
        swipeWake.removeAll { now - it.time >= 650 }
        val radiusI = dp(76f)
        val base = dp(1.65f)
        for (d in dots) {
            var best = 0f
            for (p in activePoints) {
                val dist = hypot(d.x - p.x, d.y - p.y)
                if (dist < radiusI) {
                    val f = 1f - dist / radiusI
                    val sm = f * f * (3f - 2f * f)
                    if (sm > best) best = sm
                }
            }
            for (wk in swipeWake) {
                val life = max(0f, 1f - (now - wk.time) / 650f)
                if (life > 0f) {
                    val wr = radiusI * (0.65f + 0.35f * life)
                    val dist = hypot(d.x - wk.x, d.y - wk.y)
                    if (dist < wr) {
                        val f = 1f - dist / wr
                        val v = f * f * (3f - 2f * f) * life * 0.78f
                        if (v > best) best = v
                    }
                }
            }
            val targetScale = 1f + (2.05f - 1f) * best
            d.scale += (targetScale - d.scale) * 0.065f
            d.influence += (best - d.influence) * 0.065f
            val k = d.influence
            dotPaint.color = Color.argb(
                (dotBase[3] + (dotActive[3] - dotBase[3]) * k).toInt(),
                (dotBase[0] + (dotActive[0] - dotBase[0]) * k).toInt(),
                (dotBase[1] + (dotActive[1] - dotBase[1]) * k).toInt(),
                (dotBase[2] + (dotActive[2] - dotBase[2]) * k).toInt()
            )
            canvas.drawCircle(d.x, d.y, base * d.scale, dotPaint)
        }
    }

    /** Parses the straight-segment "M x,y x,y … Z" data used by the emblem (several sub-paths per string). */
    private fun parsePath(data: String): Path {
        val path = Path()
        val tokens = data.trim().split(Regex("\\s+"))
        var i = 0
        var open = false
        while (i < tokens.size) {
            val t = tokens[i]
            when {
                t == "M" -> {
                    if (open) path.close()
                    val (x, y) = tokens[i + 1].split(",")
                    path.moveTo(x.toFloat(), y.toFloat())
                    open = true
                    i += 2
                }
                t == "Z" -> { path.close(); open = false; i++ }
                t.contains(",") -> {
                    val (x, y) = t.split(",")
                    path.lineTo(x.toFloat(), y.toFloat())
                    i++
                }
                else -> i++
            }
        }
        if (open) path.close()
        return path
    }
}
