package com.thekeeperofpie.artistalleydatabase.alley.user.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import artistalleydatabase.modules.alley.user.generated.resources.Res
import artistalleydatabase.modules.alley.user.generated.resources.alley_user_login_action
import artistalleydatabase.modules.alley.user.generated.resources.alley_user_login_prompt
import com.thekeeperofpie.artistalleydatabase.alley.models.Logo
import com.thekeeperofpie.artistalleydatabase.utils_compose.FilledTonalButton
import org.jetbrains.compose.resources.stringResource

@Composable
fun AlleyUserDiscordLoginHeader(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                stringResource(Res.string.alley_user_login_prompt),
                modifier = Modifier.weight(1f)
            )
            FilledTonalButton(
                icon = Logo.DISCORD.icon,
                text = stringResource(Res.string.alley_user_login_action),
                onClick = onClick,
            )
        }
    }
}
