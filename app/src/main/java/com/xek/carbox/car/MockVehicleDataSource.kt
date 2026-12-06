package com.xek.carbox.car

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MockVehicleDataSource: VehicleDataSource {
    private val _speed = MutableStateFlow(0f)


    override val speedKmh: StateFlow<Float> = _speed.asStateFlow()

    private var job: Job? = null
    override fun start() {
        if (job != null){
            return
        }

        job = CoroutineScope(Dispatchers.Default).launch {
         while (isActive) {
             for (i in 0..60 step 5) {
                 _speed.value = i.toFloat()
                 delay(300)
             }
             for (i in 60 downTo 0 step 5){
                 _speed.value = i.toFloat()
                 delay(300)
             }
         }
        }
    }

    override fun stop() {
        job?.cancel()
        job = null
    }
}