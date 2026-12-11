package ar.edu.unlu.molino195157;

import ar.edu.unlu.molino195157.Controlador.Controlador;
import ar.edu.unlu.molino195157.Vista.IVista;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.Util;
import ar.edu.unlu.rmimvc.cliente.Cliente;

import javax.swing.*;
import java.rmi.RemoteException;
import java.util.ArrayList;

public abstract class AppClienteBase {

    protected abstract IVista crearVista();

    protected int getPuertoClientePorDefecto() {
        return 9999;
    }

    protected int getPuertoServidorPorDefecto() {
        return 8888;
    }

    protected void despuesDeIniciar(IVista vista) {
    }

    public final void iniciarCliente() {
        ArrayList<String> ips = Util.getIpDisponibles();
        String ip = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione la IP en la que escuchará peticiones el cliente",
                "IP del cliente",
                JOptionPane.QUESTION_MESSAGE,
                null,
                ips.toArray(),
                null
        );
        if (ip == null) {
            return;
        }

        String port = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el puerto en el que escuchará peticiones el cliente",
                "Puerto del cliente",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                getPuertoClientePorDefecto()
        );
        if (port == null) {
            return;
        }

        String ipServidor = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione la IP en la corre el servidor",
                "IP del servidor",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                null
        );
        if (ipServidor == null) {
            return;
        }

        String portServidor = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el puerto en el que corre el servidor",
                "Puerto del servidor",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                getPuertoServidorPorDefecto()
        );
        if (portServidor == null) {
            return;
        }

        IVista vista = crearVista();
        Controlador controlador = new Controlador(vista);
        vista.setControlador(controlador);
        Cliente c = new Cliente(ip, Integer.parseInt(port), ipServidor, Integer.parseInt(portServidor));
        try {
            c.iniciar(controlador);
            vista.iniciar();
            despuesDeIniciar(vista);
        } catch (RemoteException | RMIMVCException e) {
            e.printStackTrace();
        }
    }
}
