package com.example.ap_sensorpractica_1410;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    TextView xCoor, yCoor, zCoor;
    TextView estadoAccel, precisionAccel;
    TextView gyroX, gyroY, gyroZ, estadoGyro, precisionGyro;
    TextView magX, magY, magZ, estadoMag, precisionMag;
    CardView cardGyro, cardMag;
    SensorManager gestorSensores;
    Sensor acelerometro, giroscopio, magnetometro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        xCoor = findViewById(R.id.xcoor);
        yCoor = findViewById(R.id.ycoor);
        zCoor = findViewById(R.id.zcoor);
        estadoAccel = findViewById(R.id.estadoAccel);
        precisionAccel = findViewById(R.id.precisionAccel);
        
        // Giroscopio
        gyroX = findViewById(R.id.gyroX);
        gyroY = findViewById(R.id.gyroY);
        gyroZ = findViewById(R.id.gyroZ);
        estadoGyro = findViewById(R.id.estadoGyro);
        precisionGyro = findViewById(R.id.precisionGyro);
        cardGyro = findViewById(R.id.cardGyro);
        
        // Magnetómetro
        magX = findViewById(R.id.magX);
        magY = findViewById(R.id.magY);
        magZ = findViewById(R.id.magZ);
        estadoMag = findViewById(R.id.estadoMag);
        precisionMag = findViewById(R.id.precisionMag);
        cardMag = findViewById(R.id.cardMag);

        gestorSensores = (SensorManager) getSystemService(SENSOR_SERVICE);
        
        // Inicializar sensores
        acelerometro = gestorSensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        giroscopio = gestorSensores.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        magnetometro = gestorSensores.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        // Configurar acelerómetro
        if (acelerometro != null) {
            gestorSensores.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI);
        } else {
            Toast.makeText(this, "Tu dispositivo no tiene acelerómetro", Toast.LENGTH_LONG).show();
        }
        
        // Configurar giroscopio
        if (giroscopio == null) {
            Toast.makeText(this, "Tu dispositivo no tiene giroscopio", Toast.LENGTH_LONG).show();
            cardGyro.setVisibility(View.GONE);
        }
        
        // Configurar magnetómetro
        if (magnetometro == null) {
            Toast.makeText(this, "Tu dispositivo no tiene magnetómetro", Toast.LENGTH_LONG).show();
            cardMag.setVisibility(View.GONE);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            xCoor.setText(String.format("X: %.2f", x));
            yCoor.setText(String.format("Y: %.2f", y));
            zCoor.setText(String.format("Z: %.2f", z));

            // Detectar movimiento
            double magnitud = Math.sqrt(x * x + y * y + z * z);
            if (magnitud > 11) {
                estadoAccel.setText("¡Demasiado movimiento! Cuidado con el terremoto");
            } else if (magnitud < 9) {
                estadoAccel.setText("¡Estás inclinando mucho el teléfono!");
            } else {
                estadoAccel.setText("Todo estable. ¡Buen control de gravedad!");
            }
        } else if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            gyroX.setText(String.format("%.2f", x));
            gyroY.setText(String.format("%.2f", y));
            gyroZ.setText(String.format("%.2f", z));
            
            // Estado del giroscopio
            double magnitud = Math.sqrt(x * x + y * y + z * z);
            if (magnitud > 0.1) {
                estadoGyro.setText("¡Rotación detectada! El dispositivo está girando");
            } else {
                estadoGyro.setText("Sin rotación. Dispositivo estable");
            }
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            magX.setText(String.format("%.2f", x));
            magY.setText(String.format("%.2f", y));
            magZ.setText(String.format("%.2f", z));
            
            // Estado del magnetómetro
            double magnitud = Math.sqrt(x * x + y * y + z * z);
            if (magnitud > 60) {
                estadoMag.setText("¡Campo magnético fuerte! Cerca de imanes");
            } else if (magnitud < 20) {
                estadoMag.setText("Campo magnético débil. Ambiente limpio");
            } else {
                estadoMag.setText("Campo magnético normal. Lectura estable");
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        String mensaje;
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_UNRELIABLE:
                mensaje = "Precisión baja: el sensor está confundido.";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                mensaje = "Precisión baja: intenta no moverlo tanto.";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                mensaje = "Precisión media: ¡va mejorando!";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                mensaje = "Precisión alta: ¡perfecto!";
                break;
            default:
                mensaje = "Estado desconocido.";
        }
        
        // Actualizar precisión del sensor correspondiente
        if (sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            precisionAccel.setText(mensaje);
        } else if (sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            precisionGyro.setText(mensaje);
        } else if (sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            precisionMag.setText(mensaje);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (acelerometro != null) {
            gestorSensores.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI);
        }
        if (giroscopio != null) {
            gestorSensores.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_UI);
        }
        if (magnetometro != null) {
            gestorSensores.registerListener(this, magnetometro, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        gestorSensores.unregisterListener(this);
    }

}