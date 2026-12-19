package ir.salehi.payam.ui.navigation

internal sealed interface ActiveScreen {
    data object Workspace : ActiveScreen
    data object NewMessage : ActiveScreen
    data class Thread(val senderAddress: String) : ActiveScreen
}