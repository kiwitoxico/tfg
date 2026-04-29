plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.grupo5.gettoday"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.grupo5.gettoday"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures { //para agilizar el binding
        viewBinding = true
    }
}

dependencies {

    // Base del proyecto
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // RecyclerView: para mostrar listas (negocios, citas, servicios)
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // ViewPager2: para las pestañas con deslizamiento
    implementation("androidx.viewpager2:viewpager2:1.1.0")

    // Fragment: para los paneles internos de cliente y negocio
    implementation("androidx.fragment:fragment:1.8.1")

    // Retrofit: librería para conectarse al servidor con HTTP
    // Sustituye a los Sockets que usaba el LoginActivity antes
    implementation("com.squareup.retrofit2:retrofit:2.9.0")

    // Gson converter: convierte automáticamente el JSON del servidor
    // en objetos Java (y al revés cuando enviamos datos)
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Tests (no tocar)
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}