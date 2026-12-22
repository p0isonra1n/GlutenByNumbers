package com.glutenbynumbers.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.glutenbynumbers.app.ui.theme.LocalExtendedColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabelGuideScreen(
    onOpenCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Supermarket Label Guide",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "How food additive numbers (INS & E-numbers) work for coeliac disease and gluten-free diets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Card 1: The Golden Rule (Numbers to Watch)
        item {
            GuideCard(
                icon = Icons.Rounded.Report,
                accentColor = extended.highRisk.foreground,
                containerColor = extended.highRisk.background,
                borderColor = extended.highRisk.border,
                title = "The Numbers to Watch Most Closely"
            ) {
                Text(
                    text = "Most food additives (100–1521) are naturally or synthetically gluten-free. The primary numbered additives that can contain gluten when derived from wheat or barley are:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                BulletPoint("234 (Nisin)", "Preservative occasionally cultured on barley. Avoid if listed as '234 (Barley)'.")
                BulletPoint("1400–1452 (Modified Starches)", "Thickeners & dextrins often made from wheat, corn, or tapioca. Avoid if listed with '(Wheat)' or on unlabelled imports.")
                BulletPoint("1100 & 1101 (Enzymes)", "Alpha-amylase and proteases can be derived from malted barley or carried on wheat starch.")

                Text(
                    text = "Tap a number to inspect details:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("234", "1100", "1400", "1412", "1422", "1442", "1450").forEach { code ->
                        AssistChip(
                            onClick = { onOpenCode(code) },
                            label = { Text(code) }
                        )
                    }
                }
            }
        }

        // Card 2: Reading AU/NZ PEAL Labels
        item {
            GuideCard(
                icon = Icons.Rounded.CheckCircle,
                accentColor = extended.glutenFree.foreground,
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = MaterialTheme.colorScheme.outline,
                title = "Reading Australian & NZ Labels (PEAL)"
            ) {
                Text(
                    text = "Under FSANZ Plain English Allergen Labelling (PEAL), food sold in Australia and New Zealand must declare gluten-containing cereals (wheat, barley, rye, oats) in bold inside the ingredient list AND in a bold 'Contains:' summary statement.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                BulletPoint("Contains: Gluten", "NOT suitable for a gluten-free diet.")
                BulletPoint("Contains: Wheat, Gluten", "NOT suitable — contains wheat-derived gluten.")
                BulletPoint("Contains: Wheat (no Gluten)", "Per Coeliac Australia, this means a highly processed wheat derivative (such as glucose syrup or caramel 150) with no gluten — suitable for coeliacs, though not for wheat allergy.")
                BulletPoint("1422 with no grain listed", "Under AU/NZ rules, a modified starch listed without '(Wheat)' comes from a gluten-free starch such as corn or tapioca.")
            }
        }

        // Card 3: Common Gluten Myths (Safe Numbers!)
        item {
            GuideCard(
                icon = Icons.Rounded.Lightbulb,
                accentColor = extended.mythFg,
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = MaterialTheme.colorScheme.outline,
                title = "Common Gluten Myths — Actually Safe!"
            ) {
                Text(
                    text = "Several additive numbers sound like gluten or malt, or can be processed from wheat, yet are confirmed gluten-free by Coeliac Australia and international food authorities:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                BulletPoint("620–625 (Glutamates / 621 MSG)", "Completely unrelated to gluten despite the similar name.")
                BulletPoint("965 (Maltitol) & 953 (Isomalt)", "Sugar alcohols — NOT barley malt. Confirmed gluten-free.")
                BulletPoint("150a–150d (Caramel Colours)", "Highly processed; Coeliac Australia confirms wheat-derived 150 is gluten-free (check imported packs for barley malt).")
                BulletPoint("420 (Sorbitol) & 575 (GDL)", "Confirmed gluten-free even when made from wheat glucose.")

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("621", "965", "150d", "420", "575", "1200").forEach { code ->
                        AssistChip(
                            onClick = { onOpenCode(code) },
                            label = { Text(code) }
                        )
                    }
                }
            }
        }

        // Card 4: Medical Disclaimer
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Important Food Safety Note",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Gluten By Numbers is an educational reference tool and is not medical advice. Labelling regulations differ by country (AU/NZ PEAL, EU, UK, US). Always inspect the product's full ingredient list, 'Contains:' statement, and precautionary cross-contact warnings, or consult your doctor or accredited practising dietitian.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun GuideCard(
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
private fun BulletPoint(lead: String, body: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = lead,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
