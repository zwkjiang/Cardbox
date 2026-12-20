package com.xek.carbox.car

import android.car.Car
import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CarVehicleDataSource(context: Context) : VehicleDataSource {

    private val appContext  = context.applicationContext
    private var car: Car? = null
    private var pm: CarPropertyManager? = null
    private val _speed = MutableStateFlow(0f)

    override val speedKmh: StateFlow<Float> = _speed.asStateFlow()

    private val callback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(value: CarPropertyValue<*>?) {
            val ms = value?.value as? Float?:return
            _speed.value = ms * 3.6f
            Log.d(TAG,"speed = ${_speed.value}")
        }

        override fun onErrorEvent(propertyId: Int, zone: Int) {
            Log.e(TAG, "onError id=$propertyId zone=$zone")
        }

    }

    override fun start() {
        if (pm != null) return

        runCatching {
            val c = Car.createCar(appContext)
            val manager = c.getCarManager(Car.PROPERTY_SERVICE) as? CarPropertyManager
                ?: error("CarPropertyManager 不可用")

            val ok = manager.registerCallback(callback, VehiclePropertyIds.PERF_VEHICLE_SPEED, 1f)
            if (!ok) error("registerCallback returned false")

            car = c
            pm = manager
            Log.d(TAG, "started, register=${true}")
        }.onFailure {
            Log.e(TAG, "start failed: ${it.message}", it)
            release()
        }
    }

    override fun stop() {
        release()
        _speed.value = 0f
    }

    private fun release(){
        pm?.let { runCatching { it.unregisterCallback(callback) } }
        pm = null
        car?.let { runCatching { it.disconnect() } }
        car = null
    }


    companion object {
        private const val TAG = "CarVehicleDataSource"
    }
}