<template>
  <view class="page">
    <view class="band">
      <text class="eyebrow">NEIGHBORHOOD / 预约簿</text>
      <text class="head">街区服务</text>
      <text class="text">选好一家店，留一个到店时间。</text>
    </view>
    <view class="spread">
      <text class="hint">当前顾客 · {{ guest==='lin'?'小林':'小余' }}</text>
      <button class="btn" :disabled="busy" @click="switchUser">切换顾客</button>
    </view>
    <view class="row">
      <input v-model="q" class="field grow" placeholder="搜索商家或地址" @confirm="load" />
      <button class="btn on" :disabled="busy" @click="load">搜索</button>
    </view>
    <view class="row">
      <button v-for="s in districts" :key="s" :class="['btn',{on:s===district}]" :disabled="busy" @click="chooseArea(s)">{{ s }}</button>
    </view>
    <view class="row">
      <button v-for="s in services" :key="s" :class="['btn',{on:s===service}]" :disabled="busy" @click="chooseType(s)">{{ s }}</button>
    </view>
    <view class="row">
      <button v-for="(d,i) in days" :key="d" :class="['btn',{on:offset===i+1}]" :disabled="busy" @click="date(i+1)">{{ d }}</button>
    </view>
    <text v-if="error" class="warn" @click="load">{{ error }} · 点击刷新</text>
    <view v-if="result">
      <text class="hint">{{ result.day }} · 点击时段预约，再点已约时段可取消</text>
      <view v-if="!result.cards.length" class="card">没有符合条件的商家。</view>
      <view v-for="card in result.cards" :key="card.shop.id" class="card">
        <view class="spread">
          <text class="title">{{ card.shop.name }}</text>
          <text class="tag">{{ card.shop.service }}</text>
        </view>
        <text class="hint">{{ card.shop.district }} · {{ card.shop.address }}</text>
        <view class="row">
          <button v-for="slot in card.slots" :key="slot.hour" :class="['btn','slot',{on:slot.state==='mine'}]"
            :disabled="busy || slot.state==='taken'" @click="book(card.shop.id,slot)">
            {{ slot.hour }}:00
            <text class="state">{{ statuses[slot.state] }}</text>
          </button>
        </view>
      </view>
    </view>
  </view>
</template>
<script setup>
import {ref,onMounted} from 'vue'
import {useScreen} from '../api.js'
const guest = ref('lin')
const districts = ['全部街区','河西','南岸']
const services = ['所有服务','维修','摄影']
const days = ['明天','后天','大后天']
const statuses = {free:'可预约',mine:'已约 · 取消',taken:'已占用'}
const district = ref(districts[0])
const service = ref(services[0])
const offset = ref(1)
const q = ref('')
const {result,error,busy,load,post} = useScreen(() => ['/shops',{
  guest:guest.value, offset:offset.value, q:q.value,
  district:district.value===districts[0] ? '' : district.value,
  service:service.value===services[0] ? '' : service.value
}])
function switchUser() { guest.value = guest.value==='lin'?'yu':'lin'; load() }
function chooseArea(s) { district.value=s; load() }
function chooseType(s) { service.value=s; load() }
function date(day) { offset.value=day; load() }
function book(shop,slot) {
  const action = slot.state==='mine' ? '/cancel' : ''
  post('/bookings'+action,{shop,day:result.value.day,hour:slot.hour,guest:guest.value})
}
onMounted(load)
</script>
<style>
.slot { flex:1; padding:10px 2px; font-size:16px; }
.state { display:block; margin-top:4px; font-size:12px; }
</style>
