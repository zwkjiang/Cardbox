package com.xek.carbox.car

import kotlinx.coroutines.flow.StateFlow

interface VehicleDataSource {
    val speedKmh: StateFlow<Float>
    fun start()
    fun stop()
}