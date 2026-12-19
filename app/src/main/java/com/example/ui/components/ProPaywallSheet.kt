package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*
import com.example.util.AccessStatus
import com.example.util.toPersian

@Composable
fun ProPaywallDialog(
    accessStatus: AccessStatus,
    onDismiss: () -> Unit,
    onOpenMyket: () -> Unit,
    onActivateCode: (String) -> Unit,
    onCopiedMessage: (String) -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    var showCodeField by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    val proFeatures = listOf(
        "دسترسی کامل به تمام روزهای برنامه تمرینی (۳ تا ۶ روزه)",
        "بازسازی و تولید نسخه جدید برنامه بر اساس پیشرفت",
        "نمودارهای پیشرفته وزن بدن، حجم تمرین و روند قدرت",
        "تنوع سه‌گانه رژیم غذایی ایرانی با پیشنهاد جایگزینی",
        "دفترچه نامحدود وزنه‌ها و تحلیل رکوردهای شخصی"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LuxuryCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            goldBorder = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(BronzeContainer)
                                .border(1.dp, ChampagneGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "نسخه پرو زرین‌فیت",
                                style = MaterialTheme.typography.titleLarge,
                                color = ChampagneGold
                            )
                            Text(
                                text = if (accessStatus.isProActivated) {
                                    "فعال‌شده روی این دستگاه"
                                } else if (accessStatus.isTrialActive) {
                                    "باقی‌مانده دوره رایگان: ${accessStatus.remainingHours.toPersian()} ساعت و ${accessStatus.remainingMinutes.toPersian()} دقیقه"
                                } else {
                                    "دوره ۲ روزه آزمایشی به پایان رسیده است"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (accessStatus.hasProAccess) EmeraldSuccess else CrimsonError
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "بستن", tint = WarmMutedText)
                    }
                }

                // Price card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GoldSoftGradientBrush)
                        .border(1.dp, ChampagneGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "پرداخت یک‌باره • دسترسی همیشگی",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmMutedText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "۶۰,۰۰۰ تومان",
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = ChampagneGold
                        )
                        Text(
                            text = "متصل به شناسه اختصاصی همین دستگاه",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmMutedText
                        )
                    }
                }

                // Features list
                proFeatures.forEach { feature ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = ChampionshipGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = feature,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryText
                        )
                    }
                }

                // Device ID Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianDeep)
                        .border(1.dp, SubtleDivider, RoundedCornerShape(14.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(accessStatus.deviceCode))
                            onCopiedMessage("کد اختصاصی دستگاه کپی شد")
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "کد اختصاصی دستگاه شما",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmMutedText
                        )
                        Text(
                            text = accessStatus.deviceCode,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ChampagneGold
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "کپی کد دستگاه",
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (!accessStatus.isProActivated) {
                    GoldPrimaryButton(
                        text = "خرید امن از مایکت • ۶۰,۰۰۰ تومان",
                        onClick = onOpenMyket,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "buy_myket_button",
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.ShoppingBag,
                                contentDescription = null,
                                tint = ObsidianVoid
                            )
                        }
                    )

                    TextButton(
                        onClick = { showCodeField = !showCodeField },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("toggle_activation_code")
                    ) {
                        Text(
                            text = if (showCodeField) "بستن بخش کد فعال‌سازی" else "کد فعال‌سازی دریافت کرده‌ام",
                            color = ChampagneGold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (showCodeField) {
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it.uppercase() },
                            label = { Text("کد ۱۲ کاراکتری فعال‌سازی") },
                            placeholder = { Text("XXXX-XXXX-XXXX") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("activation_code_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChampionshipGold,
                                unfocusedBorderColor = SubtleDivider,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText,
                                focusedLabelColor = ChampagneGold,
                                cursorColor = ChampagneGold
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                        GoldOutlinedButton(
                            text = "ثبت و فعال‌سازی نسخه پرو",
                            onClick = { onActivateCode(codeInput) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "submit_activation_code_button"
                        )
                    }
                } else {
                    Text(
                        text = "تمام امکانات حرفه‌ای برای شما فعال است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldSuccess,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (accessStatus.trialTampered && !accessStatus.isProActivated) {
                    Text(
                        text = "تغییر غیرعادی در تاریخ دستگاه یا اطلاعات ذخیره تشخیص داده شد.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonError,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
