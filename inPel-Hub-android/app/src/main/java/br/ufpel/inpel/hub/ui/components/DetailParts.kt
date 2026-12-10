package br.ufpel.inpel.hub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufpel.inpel.hub.R
import br.ufpel.inpel.hub.nav.Comment
import br.ufpel.inpel.hub.ui.theme.InpelColors
import br.ufpel.inpel.hub.ui.theme.inter
import br.ufpel.inpel.hub.ui.theme.poppins

/** White card: radius 20, 1dp inside stroke, double shadow. */
@Composable
fun DetailCard(gap: Dp, padding: PaddingValues, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .clip(shape)
            .background(InpelColors.superficie)
            .strokeInside(1.dp, InpelColors.bordaCartao, shape)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(gap),
        content = content,
    )
}

/** Circular initials avatar. */
@Composable
fun Avatar(initials: String, size: Dp, fill: Color, style: TextStyle) {
    Box(Modifier.size(size).clip(CircleShape).background(fill), contentAlignment = Alignment.Center) {
        BasicText(initials, style = style)
    }
}

/** Comment row: avatar, name and time, text, then the like and reply actions (44dp targets). */
@Composable
fun CommentItem(comment: Comment, liked: Boolean, likes: Int, onLike: () -> Unit, onReply: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Avatar(comment.initials, 36.dp, comment.avatar, inter(13.sp, 20.sp, FontWeight.Bold, InpelColors.texto))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicText(comment.name, style = inter(15.sp, 20.sp, FontWeight.SemiBold, InpelColors.texto))
                BasicText("· ${comment.whenLabel}", style = inter(14.sp, 20.sp, FontWeight.Normal, InpelColors.suave))
            }
            BasicText(comment.text, style = inter(16.sp, 24.sp, FontWeight.Normal, InpelColors.texto))
            Row(Modifier.height(44.dp), horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.fillMaxHeight().noRippleClick(onLike),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InpelIcon(
                        if (liked) R.drawable.ic_favorite_6 else R.drawable.ic_favorite_4,
                        18.dp,
                        if (liked) InpelColors.rosa else InpelColors.suave,
                        Modifier.popOnActivate(liked),
                    )
                    BasicText("Curtir · $likes", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave))
                }
                Row(Modifier.fillMaxHeight().noRippleClick(onReply), verticalAlignment = Alignment.CenterVertically) {
                    BasicText("Responder", style = inter(14.sp, 20.sp, FontWeight.SemiBold, InpelColors.suave))
                }
            }
        }
    }
}

@Composable
fun StatCard(number: String, label: String, fill: Color, modifier: Modifier, onClick: (() -> Unit)? = null) {
    Column(
        modifier
            .pressableClick(onClick)
            .fillMaxHeight()
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(fill)
            .padding(12.dp),
    ) {
        BasicText(number, style = poppins(28.sp, 32.sp, InpelColors.texto))
        BasicText(label, style = inter(14.sp, 20.sp, FontWeight.Medium, InpelColors.texto))
    }
}
