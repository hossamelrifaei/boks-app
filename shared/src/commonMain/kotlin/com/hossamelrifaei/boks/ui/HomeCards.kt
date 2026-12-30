package com.hossamelrifaei.boks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hossamelrifaei.boks.data.ActionItem
import com.hossamelrifaei.boks.data.Actions
import com.hossamelrifaei.boks.data.Insight
import com.hossamelrifaei.boks.data.Portfolio
import com.hossamelrifaei.boks.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val CardShape = RoundedCornerShape(14.dp)
private val PillShape = RoundedCornerShape(9.dp)

@Composable
private fun CreamCard(
    color: Color = Cream,
    background: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Surface(Modifier.fillMaxWidth(), CardShape, color, contentColor = Navy) {
        Column(background.fillMaxWidth().padding(16.dp), content = content)
    }

@Composable
private fun CardTitle(text: String) = Text(
    text,
    Modifier.semantics { heading() },
    fontSize = 19.sp,
    letterSpacing = (-0.4).sp,
    fontWeight = FontWeight.SemiBold,
)

@Composable
private fun CardLink(label: StringResource, onClick: () -> Unit) = Row(
    Modifier.clip(PillShape).clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
) {
    Text(stringResource(label), color = DarkGold, fontWeight = FontWeight.Medium)
    Icon(
        painterResource(Res.drawable.ic_arrow_up_right),
        contentDescription = null,
        Modifier.size(18.dp),
        tint = DarkGold,
    )
}

@Composable
internal fun EmptyPortfolio(onProperties: () -> Unit) = CreamCard {
    Overline(stringResource(Res.string.my_portfolio), GreyOnCream)
    Text(stringResource(Res.string.empty_portfolio), Modifier.padding(top = 12.dp))
    CardLink(Res.string.my_properties, onProperties)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PortfolioCard(portfolio: Portfolio, only: Boolean, onProperties: () -> Unit) = CreamCard {
    val money = { amount: String -> formatMoney(portfolio.currency, amount) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Overline(stringResource(Res.string.my_portfolio), GreyOnCream, Modifier.weight(1f))
        Text(stringResource(Res.string.your_estimates), color = GreyOnCream, fontSize = 12.sp)
    }
    Column(Modifier.padding(top = 12.dp)) {
        CardTitle(
            if (only) stringResource(Res.string.total_value)
            else stringResource(Res.string.total_value_in, portfolio.currency),
        )
    }
    Text(
        money(portfolio.totalValue),
        Modifier.padding(top = 8.dp),
        fontFamily = serif(),
        fontSize = 40.sp,
        lineHeight = 44.sp,
        letterSpacing = (-1.2).sp,
    )
    val gain = portfolio.gain
    if (gain != null) {
        val loss = gain.startsWith("-")
        val percent = portfolio.gainPercent.orEmpty()
        FlowRow(
            Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(
                    if (loss) Res.drawable.ic_trending_down else Res.drawable.ic_trending_up,
                ),
                contentDescription = null,
                Modifier.size(18.dp),
            )
            Text(formatChange(portfolio.currency, gain), fontWeight = FontWeight.SemiBold)
            Text(
                (if (percent.startsWith("-")) "" else "+") + "$percent%",
                fontWeight = FontWeight.SemiBold,
            )
            Text(stringResource(Res.string.since_purchase), color = GreyOnCream)
        }
    }
    HorizontalDivider(Modifier.padding(vertical = 16.dp), color = LineOnCream)
    // Zero means nothing was entered, because the server refuses zero amounts.
    val orDash = { amount: String -> if (amount == "0") "–" else money(amount) }
    Row {
        Figure(Res.string.total_purchase_price, orDash(portfolio.totalPurchasePrice), Modifier.weight(1f))
        Figure(Res.string.annual_rent, orDash(portfolio.annualRent), Modifier.weight(1f))
    }
    Row(Modifier.padding(top = 16.dp)) {
        Figure(
            Res.string.average_yield,
            portfolio.averageYield?.let { "$it%" } ?: "–",
            Modifier.weight(1f),
        )
        Figure(Res.string.properties_count, portfolio.propertyCount.toString(), Modifier.weight(1f))
    }
    if (portfolio.withoutValueCount > 0) {
        Text(
            stringResource(Res.string.without_value, portfolio.withoutValueCount.toString()),
            Modifier.padding(top = 12.dp),
            color = GreyOnCream,
            fontSize = 12.sp,
        )
    }
    CardLink(Res.string.my_properties, onProperties)
}

@Composable
private fun Figure(label: StringResource, value: String, modifier: Modifier) =
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Text(stringResource(label), color = GreyOnCream, fontSize = 12.sp)
        Text(value, fontWeight = FontWeight.SemiBold)
    }

@Composable
internal fun InsightCards(insights: List<Insight>, onProperty: (String) -> Unit) {
    val pager = rememberPagerState { insights.size }
    HorizontalPager(pager, pageSpacing = 12.dp, verticalAlignment = Alignment.Top) { page ->
        // The list can get shorter while the last page is still on screen.
        val insight = insights.getOrNull(page) ?: return@HorizontalPager
        CreamCard(
            color = Color.White,
            background = Modifier.heightIn(min = 190.dp).drawBehind {
                val center = Offset(size.width - 24.dp.toPx(), size.height / 2)
                drawCircle(Color(0xFFFAF9F1), 84.dp.toPx(), center)
                drawCircle(LineOnCream, 84.dp.toPx(), center, style = Stroke(1.dp.toPx()))
                drawCircle(LineOnCream, 52.dp.toPx(), center, style = Stroke(1.dp.toPx()))
            },
        ) { InsightContent(insight, page, insights.size, onProperty) }
    }
}

@Composable
private fun InsightContent(
    insight: Insight,
    page: Int,
    count: Int,
    onProperty: (String) -> Unit,
) {
    val name = insight.propertyName
    val (title, text) = when (insight.kind) {
        "VACANT" -> Res.string.insight_vacant to
            (insight.amount?.let {
                stringResource(
                    Res.string.insight_vacant_text,
                    name,
                    formatMoney(insight.currency, it),
                )
            } ?: stringResource(Res.string.insight_vacant_no_rent, name))

        "UPDATE_VALUE" -> Res.string.insight_update to
            (insight.date?.let { stringResource(Res.string.insight_update_text, name, dateText(it)) }
                ?: stringResource(Res.string.insight_update_none, name))

        else -> Res.string.insight_gain to
            stringResource(Res.string.insight_gain_text, name, "${insight.percent}%")
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painterResource(Res.drawable.ic_sparkles),
            contentDescription = null,
            Modifier.border(1.dp, LineOnCream, PillShape).padding(6.dp).size(18.dp),
            tint = DarkGold,
        )
        Overline(stringResource(Res.string.insights), GreyOnCream, Modifier.padding(start = 10.dp))
    }
    Column(Modifier.padding(top = 16.dp, bottom = 4.dp)) { CardTitle(stringResource(title)) }
    Text(text, color = GreyOnCream)
    CardLink(Res.string.have_a_look) { onProperty(insight.propertyId) }
    Text(
        stringResource(Res.string.insight_source, (page + 1).toString(), count.toString()),
        fontSize = 12.sp,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ActionCenter(
    actions: Actions,
    busy: Boolean,
    model: HomeViewModel,
    modifier: Modifier,
) = Column(modifier) {
    var showHistory by rememberSaveable { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }

    Overline(stringResource(Res.string.attention), Gold)
    Text(
        stringResource(Res.string.action_center),
        Modifier.padding(top = 8.dp, bottom = 12.dp).semantics { heading() },
        fontSize = 22.sp,
        letterSpacing = (-0.5).sp,
        fontWeight = FontWeight.SemiBold,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val label = stringResource(Res.string.add_action)
        Row(
            Modifier.clip(PillShape).background(Cream)
                .clickable(enabled = !busy, role = Role.Button) { adding = true }
                .semantics { contentDescription = label }
                .heightIn(min = 48.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(painterResource(Res.drawable.ic_plus), null, Modifier.size(18.dp), tint = Navy)
            Text(stringResource(Res.string.add), color = Navy, fontWeight = FontWeight.SemiBold)
        }
        Pill(Res.string.active, actions.active.size, !showHistory) { showHistory = false }
        Pill(Res.string.history, actions.history.size, showHistory) { showHistory = true }
    }
    Column(Modifier.padding(top = 16.dp)) {
        CreamCard {
            val items = if (showHistory) actions.history else actions.active
            if (items.isEmpty()) {
                Text(
                    stringResource(if (showHistory) Res.string.no_history else Res.string.no_active),
                    color = GreyOnCream,
                )
            }
            items.forEach { ActionRow(it, done = showHistory, busy, model) }
        }
    }

    if (adding) {
        AddActionDialog(onCancel = { adding = false }) { title, dueOn ->
            adding = false
            model.addAction(title, dueOn)
        }
    }
}

@Composable
private fun Pill(label: StringResource, count: Int, selected: Boolean, onClick: () -> Unit) = Row(
    Modifier.clip(PillShape)
        .background(if (selected) Cream else Color.Transparent)
        .border(1.dp, if (selected) Cream else Color(0xFF4A5864), PillShape)
        .selectable(selected, role = Role.Tab, onClick = onClick)
        .heightIn(min = 48.dp).padding(horizontal = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
) {
    val color = if (selected) Navy else Color(0xFFAEB8C1)
    Text(stringResource(label), color = color)
    Text(count.toString(), color = if (selected) GreyOnCream else color)
}

@Composable
private fun ActionRow(action: ActionItem, done: Boolean, busy: Boolean, model: HomeViewModel) = Row(
    Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
) {
    Checkbox(
        done,
        { model.completeAction(action.id, it) },
        Modifier.semantics { contentDescription = action.title },
        enabled = !busy,
        colors = CheckboxDefaults.colors(
            checkedColor = Navy,
            uncheckedColor = GreyOnCream,
            checkmarkColor = Cream,
        ),
    )
    Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
        Text(action.title, fontWeight = FontWeight.Medium)
        val due = action.dueOn
        if (due != null && !done) {
            // Dates written like 2021-03-15 sort correctly as text.
            val late = due < today().toString()
            Text(
                stringResource(if (late) Res.string.overdue else Res.string.due, dateText(due)),
                color = if (late) RedOnCream else GreyOnCream,
                fontSize = 13.sp,
            )
        }
    }
    if (done) {
        TextButton({ model.deleteAction(action.id) }, enabled = !busy) {
            Text(stringResource(Res.string.delete), color = RedOnCream)
        }
    }
}

@Composable
private fun AddActionDialog(onCancel: () -> Unit, onSave: (String, String?) -> Unit) {
    var title by remember { mutableStateOf("") }
    var dueOn by remember { mutableStateOf<String?>(null) }
    var wrong by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.add_action)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                FormField(
                    Res.string.action_title,
                    title,
                    { title = it; wrong = false },
                    enabled = true,
                )
                DateField(
                    Res.string.action_due,
                    dueOn,
                    enabled = true,
                    onChange = { dueOn = it },
                    onClear = { dueOn = null },
                    allowFuture = true,
                )
                if (wrong) Messages(Res.string.error_action, notice = null)
            }
        },
        confirmButton = {
            TextButton({
                if (title.trim().length in 1..200) onSave(title, dueOn) else wrong = true
            }) { Text(stringResource(Res.string.save)) }
        },
        dismissButton = { TextButton(onCancel) { Text(stringResource(Res.string.cancel)) } },
    )
}
