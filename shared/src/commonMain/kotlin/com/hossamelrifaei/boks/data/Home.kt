package com.hossamelrifaei.boks.data

import io.ktor.client.call.body
import io.ktor.http.HttpMethod
import kotlinx.serialization.Serializable

@Serializable
data class Home(
    val displayName: String,
    /** One for each currency. */
    val portfolios: List<Portfolio>,
    val insights: List<Insight>,
    val actions: Actions,
)

@Serializable
data class Portfolio(
    val currency: String,
    val propertyCount: Int,
    val withoutValueCount: Int,
    val totalValue: String,
    val totalPurchasePrice: String,
    val gain: String?,
    val gainPercent: String?,
    val annualRent: String,
    val averageYield: String?,
)

/** [kind] is text, so a new kind on the server cannot break an older app. */
@Serializable
data class Insight(
    val kind: String,
    val propertyId: String,
    val propertyName: String,
    val currency: String,
    val amount: String?,
    val percent: String?,
    val date: String?,
)

@Serializable
data class Actions(val active: List<ActionItem>, val history: List<ActionItem>)

@Serializable
data class ActionItem(val id: String, val title: String, val dueOn: String?)

@Serializable
class CreateActionRequest(val title: String, val dueOn: String?)

@Serializable
class CompleteActionRequest(val completed: Boolean)

class HomeRepository(private val api: ApiClient) {
    suspend fun load(): Home = api.sendSignedIn(HttpMethod.Get, "/home").body()

    suspend fun addAction(title: String, dueOn: String?) {
        api.sendSignedIn(HttpMethod.Post, "/actions", CreateActionRequest(title, dueOn))
    }

    suspend fun completeAction(id: String, completed: Boolean) {
        api.sendSignedIn(HttpMethod.Patch, "/actions/$id", CompleteActionRequest(completed))
    }

    suspend fun deleteAction(id: String) {
        api.sendSignedIn(HttpMethod.Delete, "/actions/$id")
    }
}
