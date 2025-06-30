package com.karanchuk.auratesttask.common

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.karanchuk.auratesttask.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

interface NetworkConnectivityObserver {
    val isOnline: Flow<Boolean>

    companion object {
        fun create(
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
            cm: ConnectivityManager,
        ): NetworkConnectivityObserver {
            return NetworkConnectivityObserverImpl(
                ioDispatcher = ioDispatcher,
                cm = cm,
            )
        }
    }
}

@Singleton
class NetworkConnectivityObserverImpl @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val cm: ConnectivityManager,
) : NetworkConnectivityObserver {

    override val isOnline: Flow<Boolean> = callbackFlow {

        // Helper that returns true only if Wi-Fi or Cellular is up
        fun checkWifiOrCellular(caps: NetworkCapabilities?): Boolean =
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true ||
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val callback = object : ConnectivityManager.NetworkCallback() {
            // Called when a new default network is available or its capabilities change
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                trySend(checkWifiOrCellular(caps))
            }
            // Called when the default network is completely lost
            override fun onLost(network: Network) {
                trySend(false)
            }
        }

        // Watch *all* internet-capable networks
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        cm.registerNetworkCallback(request, callback)

        // Emit initial state
        val activeCaps = cm.getNetworkCapabilities(cm.activeNetwork)
        trySend(checkWifiOrCellular(activeCaps))

        awaitClose { cm.unregisterNetworkCallback(callback) }
    }
        .distinctUntilChanged()
        .conflate()
        .flowOn(ioDispatcher)
}