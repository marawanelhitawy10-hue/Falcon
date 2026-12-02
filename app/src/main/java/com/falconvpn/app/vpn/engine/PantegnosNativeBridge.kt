package com.falconvpn.app.vpn.engine

import android.content.Context
import go.Seq
import mobilebridge.Mobilebridge

/**

* Native bridge between Falcon VPN and Pantegnos HC decoder.

* 

* Supports inspection and decryption of configuration files.

* Does not convert unsupported HC transport modes into VPN outbounds.
  */
  object PantegnosNativeBridge {
  
  private const val MAX_INPUT_BYTES = 4 * 1024 * 1024
  
  @Volatile
  private var initialized = false
  
  private val initializationLock = Any()
  
  /**
  
  * Initialize the gomobile runtime.
  
  * Must be called before inspect() or decrypt().
    */
    fun initialize(context: Context) {
    if (initialized) return
    
    synchronized(initializationLock) {
    if (initialized) return
    
     val appContext = context.applicationContext

 // Provide Android context to the Go runtime first.
 Seq.setContext(appContext)

 // Initialize generated native bridge.
 Mobilebridge.touch()

 initialized = true
    
    }
    }
  
  /**
  
  * Inspect an HC configuration without decrypting it.
  
  * Returns the original JSON/text response from Pantegnos.
    */
    fun inspect(
    context: Context,
    fileName: String,
    data: ByteArray
    ): String {
    validateInput(fileName, data)
    initialize(context)
    
    return Mobilebridge.inspectJSON(fileName, data)
    }
  
  /**
  
  * Decrypt an HC configuration.
  
  * Returns the original JSON/text response from Pantegnos.
    */
    fun decrypt(
    context: Context,
    fileName: String,
    data: ByteArray,
    password: String = ""
    ): String {
    validateInput(fileName, data)
    initialize(context)
    
    return Mobilebridge.decryptJSON(
    fileName,
    data,
    password
    )
    }
  
  private fun validateInput(
  fileName: String,
  data: ByteArray
  ) {
  require(fileName.isNotBlank()) {
  "Configuration file name is empty."
  }
  
   require(data.isNotEmpty()) {
     "Configuration file is empty."
 }

 require(data.size <= MAX_INPUT_BYTES) {
     "Configuration file exceeds the 4 MB limit."
 }
  
  }
  }
