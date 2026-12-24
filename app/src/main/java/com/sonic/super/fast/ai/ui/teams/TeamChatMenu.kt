package com.sonic.`super`.fast.ai.ui.teams

import com.sonic.`super`.fast.ai.ui.components.ChatMenuDivider
import com.sonic.`super`.fast.ai.ui.components.ChatMenuRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.sonic.`super`.fast.ai.data.teams.TeamCore
import com.sonic.`super`.fast.ai.domain.model.Conversation
import com.sonic.`super`.fast.ai.ui.chat.ChatViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import com.sonic.`super`.fast.ai.i18n.L

/** A chat handed to a member from the chat's ⋮ menu (docs/teams/03-conversations.md § DMs). */
object TeamChatMenu {
    data class Action(val adopt: Boolean, val conv: Conversation, val task: Boolean = false)
    val action = MutableStateFlow<Action?>(null)
}

/** The Teams items of a chat's ⋮ menu: "Continue with a member…" and "Make this chat a member's…". */
@Composable
fun TeamChatMenuItems(conv: Conversation, onClose: () -> Unit) {
    val members by TeamCore.members.collectAsState()
    if (!TeamCore.attached || members.isEmpty() || conv.readOnly) return
    ChatMenuDivider()
    if (TeamCore.memberOfChat(conv.id) != null) {
        // A member's chat continues in a fresh chat with a summary.
        ChatMenuRow(L.teams.teamChatMenu.startFreshNow, Icons.Outlined.Groups) {
            onClose()
            if (TeamCore.startFreshNext(conv.id)) com.sonic.`super`.fast.ai.ui.components.AppToastHelper.showToast(
                L.teams.teamChatMenu.yourNextMessageContinuesInA, com.sonic.`super`.fast.ai.ui.components.ChatToastType.INFO)
        }
        return
    }
    ChatMenuRow(L.teams.teamChatMenu.continueWithAMember, Icons.Outlined.Groups) {
        onClose()
        TeamChatMenu.action.value = TeamChatMenu.Action(adopt = false, conv = conv)
    }
    ChatMenuRow(L.teams.teamChatMenu.giveAsTask, Icons.Outlined.Groups) {
        onClose()
        TeamChatMenu.action.value = TeamChatMenu.Action(adopt = false, conv = conv, task = true)
    }
    if (members.any { it.agentKind == conv.agent }) {
        ChatMenuRow(L.teams.teamChatMenu.makeThisChatAMembers, Icons.Outlined.PersonAdd) {
            onClose()
            TeamChatMenu.action.value = TeamChatMenu.Action(adopt = true, conv = conv)
        }
    }
}

/** The member picker those items open (lives on the chat screen: the menu itself closes first). */
@Composable
fun TeamChatMenuDialogs(vm: ChatViewModel) {
    val action by TeamChatMenu.action.collectAsState()
    val a = action ?: return
    if (a.task) {
        val msgs = if (vm.currentConversation.value?.id == a.conv.id) vm.messages.value else emptyList()
        val tail = remember(a) { com.sonic.`super`.fast.ai.data.teams.run.FreshChats.transcriptOf(msgs, maxChars = 6_000) }
        NewTaskDialog(presetBrief = L.teams.teamChatMenu.takeOverTheWorkOfMy(a.conv.title.take(60), tail),
            onDismiss = { TeamChatMenu.action.value = null }, onCreated = { TeamsNav.openTask(it) })
        return
    }
    val members by TeamCore.members.collectAsState()
    val choices = if (a.adopt) members.filter { it.agentKind == a.conv.agent } else members
    MemberPickDialog(choices, onDismiss = { TeamChatMenu.action.value = null }) { m ->
        TeamChatMenu.action.value = null
        if (a.adopt) {
            TeamCore.adoptChat(a.conv.id, m.id)
                .onSuccess { com.sonic.`super`.fast.ai.ui.components.AppToastHelper.showToast(L.teams.teamChatMenu.thisChatIsNowNameS(m.name), com.sonic.`super`.fast.ai.ui.components.ChatToastType.INFO) }
                .onFailure { com.sonic.`super`.fast.ai.ui.components.AppToastHelper.showToast(it.message ?: L.teams.teamChatMenu.couldNotHandOverTheChat, com.sonic.`super`.fast.ai.ui.components.ChatToastType.ERROR) }
        } else if (a.conv.agent == com.sonic.`super`.fast.ai.domain.model.AgentKind.LOCAL) {
            TeamsNav.showUnsupportedAgent()
        } else {
            val msgs = if (vm.currentConversation.value?.id == a.conv.id) vm.messages.value else emptyList()
            TeamCore.continueWith(m.id, a.conv, msgs)
        }
    }
}
