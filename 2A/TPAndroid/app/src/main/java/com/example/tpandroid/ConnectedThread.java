package com.example.tpandroid;

import static android.content.ContentValues.TAG;

import android.bluetooth.BluetoothSocket;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.example.tpandroid.WaitLinkServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

    // Thread dédié à la gestion de la connexion Bluetooth établie : lecture et écriture de flux
public class ConnectedThread extends Thread {
        // Socket Bluetooth utilisé pour la communication avec l’autre appareil
    private final BluetoothSocket mmSocket;
        // Flux d’entrée pour la réception de données depuis la socket
    private final InputStream mmInStream;
        // Flux de sortie pour l’envoi de données vers l’autre appareil
    private final OutputStream mmOutStream;
        // Buffer temporaire pour stocker les octets lus depuis le flux d’entrée
    private byte[] mmBuffer; // Buffer temporaire pour stocker les octets lus depuis le flux d’entrée
    private Handler handler;

    // Constructeur : initialise la socket, les flux et le handler pour échanger avec l’UI
    public ConnectedThread(BluetoothSocket socket, Handler handler) {
        // Récupération de la socket passée par le service d’acceptation
        this.mmSocket = socket;
        this.handler = handler;
        InputStream tmpIn = null;
        OutputStream tmpOut = null;

        // Tentative d’ouverture du flux d’entrée
        // Initialize streams
        try {
            tmpIn = socket.getInputStream();
        } catch (IOException e) {
            Log.e(TAG, "Error occurred when creating input stream", e);
        }
        // Tentative d’ouverture du flux de sortie
        try {
            tmpOut = socket.getOutputStream();
        } catch (IOException e) {
            Log.e(TAG, "Error occurred when creating output stream", e);
        }

        this.mmInStream = tmpIn;
        this.mmOutStream = tmpOut;
        Log.d(TAG, "ConnectedThread: input and output streams initialized");
        // Les flux sont prêts, lancement de la méthode run() pour l’écoute
    }

    // Boucle d’écoute : lit en continu les données entrantes tant que la connexion est active
    public void run() {
        Log.d(TAG, "ConnectedThread run: start listening for incoming data in socket" + mmSocket);
        // Allocation du buffer de lecture (taille maximale envisagée)
        mmBuffer = new byte[2048];
        int numBytes; // bytes returned from read()
        // TODO : décommenter et implémenter la boucle de lecture si nécessaire

        // Keep listening to the InputStream until an exception occurs.
        while (true) {
            try {
                // Read from the InputStream.
                numBytes = mmInStream.read(mmBuffer);
                Log.d(TAG, "ConnectedThread run: read " + numBytes + " bytes");
                // Send the obtained bytes to the UI activity.
                Message readMsg = handler.obtainMessage(
                        WaitLinkServer.MessageConstants.MESSAGE_READ, numBytes, -1,
                        mmBuffer);
                readMsg.sendToTarget();
            } catch (IOException e) {
                Log.d(TAG, "Input stream was disconnected", e);
                break;
            }
        }

    }

    // Envoi de données vers l’autre appareil via le flux de sortie
    // Call this from the main activity to send data to the remote device.
    public void write(byte[] bytes) {
        try {
            // Écriture des octets fournis dans le flux Bluetooth
            mmOutStream.write(bytes);
            // Notification de l’écriture réussie pour l’UI
            Log.d(TAG, "ConnectedThread write: wrote " + bytes.length + " bytes");

            // Share the sent message with the UI activity.
            Message writtenMsg = handler.obtainMessage(
                    WaitLinkServer.MessageConstants.MESSAGE_WRITE, -1, -1, mmBuffer);
            writtenMsg.sendToTarget();
        } catch (IOException e) {
            Log.e(TAG, "Error occurred when sending data", e);

            // Send a failure message back to the activity.
            Message writeErrorMsg =
                    handler.obtainMessage(WaitLinkServer.MessageConstants.MESSAGE_TOAST);
            Bundle bundle = new Bundle();
            bundle.putString("toast",
                    "Couldn't send data to the other device");
            writeErrorMsg.setData(bundle);
            handler.sendMessage(writeErrorMsg);
        }
    }

    // Fermeture de la connexion Bluetooth et libération des ressources
    // Call this method from the main activity to shut down the connection.
    public void cancel() {
        try {
            // Tentative de fermeture de la socket Bluetooth
            mmSocket.close();
        } catch (IOException e) {
            Log.e(TAG, "Could not close the connect socket", e);
        }
    }
}