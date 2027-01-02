package com.homemadefood.app.ui.support

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.homemadefood.app.data.model.*
import com.homemadefood.app.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

private class SupportApiFailure(val status:Int,message:String):Exception(message)
data class SupportTicketsState(val items:List<SupportTicketSummary> = emptyList(),val page:Int=1,val hasMore:Boolean=false,val detail:SupportTicketDetail?=null,val busy:Boolean=false,val error:String?=null,val status:String?=null,val denied:Boolean=false)
class SupportTicketsViewModel(private val admin:Boolean,private val producer:Boolean):ViewModel() {
 private val api=RetrofitClient.supportApiService
 private val mutable=MutableStateFlow(SupportTicketsState())
 val state=mutable.asStateFlow()
 init { refreshList() }
 private suspend fun <T> data(response:Response<ApiResponse<T>>):T {
  if(response.isSuccessful && response.body()?.success==true && response.body()?.data!=null)return response.body()!!.data!!
  val message=runCatching {JSONObject(response.errorBody()?.string().orEmpty()).optString("message").takeIf {it.isNotBlank()}}.getOrNull()?:"İşlem tamamlanamadı. Tekrar deneyin."
  throw SupportApiFailure(response.code(),message)
 }
 private fun task(action:suspend ()->Unit) {
  if(mutable.value.busy)return
  mutable.value=mutable.value.copy(busy=true,error=null)
  viewModelScope.launch {
   try {action()}
   catch(cancelled:CancellationException){throw cancelled}
   catch(e:SupportApiFailure){
    mutable.value=if(e.status==401 || e.status==403) SupportTicketsState(error="Bu işlem için oturumunuzu ve yetkinizi kontrol edin.",denied=true) else mutable.value.copy(error=e.message)
   }
   catch(_:IOException){mutable.value=mutable.value.copy(error="Bağlantı kurulamadı. Bilgilerinizin gönderilip gönderilmediğini kontrol etmek için yenileyebilir veya tekrar deneyebilirsiniz.")}
   catch(_:Exception){mutable.value=mutable.value.copy(error="Destek talepleri şu anda alınamadı. Tekrar deneyin.")}
   finally {mutable.value=mutable.value.copy(busy=false)}
  }
 }
 private suspend fun page(number:Int):SupportPage=if(admin)data(api.all(number,mutable.value.status)) else data(api.mine(number,mutable.value.status,if(producer)"Producer" else "Customer"))
 fun refreshList()=task {
  val result=page(1);mutable.value=mutable.value.copy(items=result.items,page=1,hasMore=result.hasMore,detail=null,denied=false)
 }
 fun filter(status:String?) {if(mutable.value.busy)return;mutable.value=mutable.value.copy(status=status);refreshList()}
 fun more() {if(!mutable.value.hasMore)return;task {
  val result=page(mutable.value.page+1);mutable.value=mutable.value.copy(items=(mutable.value.items+result.items).distinctBy{it.id},page=result.page,hasMore=result.hasMore)
 }}
 fun open(id:Int)=task {mutable.value=mutable.value.copy(detail=data(api.detail(id)),denied=false)}
 fun refreshDetail() {val id=mutable.value.detail?.ticket?.id?:return;open(id)}
 fun older() {val current=mutable.value.detail?:return;if(!current.hasOlderMessages)return;task {
  val result=data(api.detail(current.ticket.id,current.messages.minOfOrNull{it.id}));mutable.value=mutable.value.copy(detail=current.copy(messages=(result.messages+current.messages).distinctBy{it.id}.sortedBy{it.id},hasOlderMessages=result.hasOlderMessages))
 }}
 fun create(request:CreateSupportTicketRequest,done:()->Unit)=task {mutable.value=mutable.value.copy(detail=data(api.create(request)));done()}
 fun reply(key:String,body:String,done:()->Unit) {val t=mutable.value.detail?.ticket?:return;task {
  mutable.value=mutable.value.copy(detail=data(api.reply(t.id,ReplySupportRequest(key,t.version,body.trim()))));done()
 }}
 fun status(key:String,value:String,body:String,done:()->Unit) {if(!admin)return;val t=mutable.value.detail?.ticket?:return;task {
  mutable.value=mutable.value.copy(detail=data(api.status(t.id,ChangeSupportStatusRequest(key,t.version,value,body.trim()))));done()
 }}
 class Factory(private val admin:Boolean,private val producer:Boolean):ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST") override fun <T:ViewModel> create(modelClass:Class<T>):T=SupportTicketsViewModel(admin,producer) as T
 }
}
