package com.hossamelrifaei.boks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hossamelrifaei.boks.data.Home
import com.hossamelrifaei.boks.resources.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

private enum class Tab(val label: StringResource, val icon: DrawableResource) {
    HOME(Res.string.tab_home, Res.drawable.ic_house),
    LAUNCHES(Res.string.tab_launches, Res.drawable.ic_rocket),
    AI(Res.string.tab_ai, Res.drawable.ic_sparkles),
    NEWS(Res.string.tab_news, Res.drawable.ic_newspaper),
    PRO(Res.string.tab_pro, Res.drawable.ic_crown),
}

/** Small spaced capitals, used above titles. */
@Composable
internal fun Overline(text: String, color: Color, modifier: Modifier = Modifier) = Text(
    text.uppercase(),
    modifier,
    color = color,
    fontSize = 12.sp,
    fontWeight = FontWeight.SemiBold,
    letterSpacing = 1.6.sp,
)

@Composable
internal fun HomeScreen(
    model: HomeViewModel,
    onProperties: () -> Unit,
    onProperty: (String) -> Unit,
    onProfile: () -> Unit,
) {
    val state by model.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    val scope = rememberCoroutineScope()
    val actionCenter = remember { BringIntoViewRequester() }
    val home = state.home
    // Runs each time the screen appears, so changes made elsewhere show up.
    LaunchedEffect(Unit) { model.load() }

    Box(Modifier.fillMaxSize().background(Navy)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            TopBar(
                initials = initials(home?.displayName.orEmpty()),
                dueSoon = home != null && home.actions.active.any { isDueSoon(it.dueOn) },
                onProperties = onProperties,
                onProfile = onProfile,
                onBell = {
                    tab = Tab.HOME
                    scope.launch { actionCenter.bringIntoView() }
                },
            )
            HorizontalDivider()
            when {
                tab != Tab.HOME -> ComingSoon(tab)
                home != null -> Content(home, state, model, actionCenter, onProperties, onProperty)
                else -> Column(Modifier.padding(24.dp)) {
                    if (state.busy) CircularProgressIndicator()
                    Messages(state.error, notice = null)
                    if (!state.busy) MainButton(Res.string.try_again, busy = false, model::load)
                }
            }
        }
        BottomBar(tab, { tab = it }, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun Content(
    home: Home,
    state: HomeUiState,
    model: HomeViewModel,
    actionCenter: BringIntoViewRequester,
    onProperties: () -> Unit,
    onProperty: (String) -> Unit,
) = Box(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    contentAlignment = Alignment.TopCenter,
) {
    Column(Modifier.widthIn(max = 600.dp).padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(32.dp))
        Overline(todayText(), Gold)
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(Res.string.welcome, firstName(home.displayName)),
            Modifier.semantics { heading() },
            fontSize = 28.sp,
            lineHeight = 34.sp,
            letterSpacing = (-0.8).sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(Res.string.tagline),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Messages(state.error, notice = null)

        if (home.portfolios.isEmpty()) EmptyPortfolio(onProperties)
        home.portfolios.forEachIndexed { index, portfolio ->
            PortfolioCard(portfolio, only = home.portfolios.size == 1, onProperties)
            if (index < home.portfolios.lastIndex) Spacer(Modifier.height(16.dp))
        }
        if (home.insights.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            InsightCards(home.insights, onProperty)
        }
        Spacer(Modifier.height(40.dp))
        ActionCenter(
            home.actions,
            state.busy,
            model,
            Modifier.bringIntoViewRequester(actionCenter),
        )
        // Room to scroll the last item clear of the bottom bar.
        Spacer(Modifier.navigationBarsPadding().height(120.dp))
    }
}

@Composable
private fun todayText(): String {
    val today = remember { today() }
    val weekdays = stringArrayResource(Res.array.weekdays)
    val months = stringArrayResource(Res.array.months_long)
    return stringResource(
        Res.string.today,
        weekdays.getOrElse(today.dayOfWeek.ordinal) { "" },
        months.getOrElse(today.month.ordinal) { "" },
        today.day.toString(),
        today.year.toString(),
    )
}

@Composable
private fun TopBar(
    initials: String,
    dueSoon: Boolean,
    onProperties: () -> Unit,
    onProfile: () -> Unit,
    onBell: () -> Unit,
) = Row(
    Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Box {
        IconButton({ menuOpen = true }) {
            Icon(painterResource(Res.drawable.ic_menu), stringResource(Res.string.menu))
        }
        DropdownMenu(menuOpen, { menuOpen = false }) {
            DropdownMenuItem(
                { Text(stringResource(Res.string.my_properties)) },
                { menuOpen = false; onProperties() },
            )
            DropdownMenuItem(
                { Text(stringResource(Res.string.profile)) },
                { menuOpen = false; onProfile() },
            )
        }
    }
    Text(
        "BOKS.",
        Modifier.weight(1f).padding(start = 8.dp),
        fontSize = 28.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-1.2).sp,
        style = LocalTextStyle.current.copy(textGeometricTransform = TextGeometricTransform(1.15f)),
    )
    Box {
        IconButton(onBell) {
            Icon(painterResource(Res.drawable.ic_bell), stringResource(Res.string.notifications))
        }
        if (dueSoon) {
            Box(
                Modifier.align(Alignment.TopEnd).offset((-10).dp, 10.dp)
                    .size(7.dp).background(Gold, CircleShape),
            )
        }
    }
    val profile = stringResource(Res.string.profile)
    Box(
        Modifier.padding(start = 4.dp, end = 12.dp).size(48.dp).clip(CircleShape)
            .clickable(role = Role.Button, onClick = onProfile)
            .semantics { contentDescription = profile },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(40.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                initials,
                Modifier.clearAndSetSemantics {},
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ComingSoon(tab: Tab) = Column(
    Modifier.fillMaxSize().padding(24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    Icon(painterResource(tab.icon), contentDescription = null, Modifier.size(40.dp), tint = Gold)
    // The tab below already says its name.
    Text(stringResource(Res.string.coming_soon), style = MaterialTheme.typography.titleLarge)
}

private val BarShape = RoundedCornerShape(36.dp)

@Composable
private fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier) = Box(
    // Fades the page out, so the phone's own buttons stay readable below the bar.
    modifier.fillMaxWidth()
        .background(Brush.verticalGradient(0f to Color.Transparent, 0.5f to Navy))
        .navigationBarsPadding()
        .padding(start = 8.dp, end = 8.dp, top = 24.dp, bottom = 8.dp),
    contentAlignment = Alignment.Center,
) {
    Row(
        Modifier.widthIn(max = 600.dp).fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Color(0xFF667078), Color(0xFF233444))), BarShape)
            .border(1.dp, Color(0x66FFFFFF), BarShape)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tab.entries.forEach { tab ->
            val active = tab == selected
            if (tab == Tab.AI) {
                // Larger than the bar, so it stands out above and below it.
                Box(Modifier.weight(1f).height(56.dp), contentAlignment = Alignment.Center) {
                    TabButton(
                        tab,
                        active,
                        onSelect,
                        Modifier.requiredSize(70.dp).clip(CircleShape).background(Navy)
                            .border(1.dp, Color(0x40FFFFFF), CircleShape),
                    )
                }
            } else {
                // The longest name gets more room.
                TabButton(
                    tab,
                    active,
                    onSelect,
                    Modifier.weight(if (tab == Tab.LAUNCHES) 1.4f else 1f)
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (active) Color(0x33FFFFFF) else Color.Transparent),
                )
            }
        }
    }
}

@Composable
private fun TabButton(tab: Tab, active: Boolean, onSelect: (Tab) -> Unit, modifier: Modifier) {
    val color = if (active) Color(0xFFF1E3BC) else Cream
    Column(
        modifier.selectable(active, role = Role.Tab) { onSelect(tab) },
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(tab.icon), contentDescription = null, tint = color)
        Text(
            stringResource(tab.label),
            color = color,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
