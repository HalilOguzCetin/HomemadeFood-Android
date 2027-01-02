package com.homemadefood.app.data.model

data class SupportTicketSummary(val id:Int,val subject:String,val category:String,val context:String,val orderId:Int?,val status:String,val version:Int,val createdAtUtc:String,val updatedAtUtc:String,val requesterName:String)
data class SupportMessage(val id:Int,val authorKind:String,val type:String,val body:String,val fromStatus:String?,val toStatus:String?,val createdAtUtc:String)
data class SupportTicketDetail(val ticket:SupportTicketSummary,val messages:List<SupportMessage>,val hasOlderMessages:Boolean)
data class SupportPage(val items:List<SupportTicketSummary>,val page:Int,val hasMore:Boolean)
data class CreateSupportTicketRequest(val requestId:String,val context:String,val category:String,val subject:String,val body:String,val orderId:Int?)
data class ReplySupportRequest(val requestId:String,val expectedVersion:Int,val body:String)
data class ChangeSupportStatusRequest(val requestId:String,val expectedVersion:Int,val status:String,val body:String)
