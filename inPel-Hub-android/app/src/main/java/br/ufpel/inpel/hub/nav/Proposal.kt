package br.ufpel.inpel.hub.nav

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class Proposal(val idea: Idea, val replyLabel: String)

var lastProposal: Proposal? by mutableStateOf(null)
