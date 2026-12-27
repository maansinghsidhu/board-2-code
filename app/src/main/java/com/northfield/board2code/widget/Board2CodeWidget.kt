package com.northfield.board2code.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.board2code.MainActivity
import com.northfield.board2code.R
import com.northfield.board2code.ui.BoardViewModel

class Board2CodeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = Board2CodeWidget()
}

class Board2CodeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        provideContent {
            GlanceTheme {
                WidgetContent(context)
            }
        }
    }

    @Composable
    private fun WidgetContent(context: Context) {
        val scanBoardIntent =
            Intent(context, MainActivity::class.java).apply {
                action = BoardViewModel.ACTION_SCAN_BOARD
            }
        val scanTableIntent =
            Intent(context, MainActivity::class.java).apply {
                action = BoardViewModel.ACTION_SCAN_TABLE
            }

        Column(
            modifier =
                GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A))
                    .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.app_name),
                style =
                    TextStyle(
                        color = ColorProvider(Color(0xFFF8FAFC)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
            )
            Text(
                text = context.getString(R.string.widget_subtitle),
                style =
                    TextStyle(
                        color = ColorProvider(Color(0xFF94A3B8)),
                        fontSize = 12.sp,
                    ),
            )
            Spacer(modifier = GlanceModifier.height(10.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = context.getString(R.string.widget_action_scan),
                    style =
                        TextStyle(
                            color = ColorProvider(Color(0xFFFFFFFF)),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    modifier =
                        GlanceModifier
                            .background(Color(0xFF2563EB))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .clickable(actionStartActivity(scanBoardIntent)),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = context.getString(R.string.widget_action_table),
                    style =
                        TextStyle(
                            color = ColorProvider(Color(0xFF052E16)),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    modifier =
                        GlanceModifier
                            .background(Color(0xFF34D399))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .clickable(actionStartActivity(scanTableIntent)),
                )
            }
        }
    }
}
