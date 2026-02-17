package tcpclient;
import java.net.*;
import java.io.*;

public class TCPClient {

    // variabler 
    private boolean shutdown;  // om client ska stänga efter att ha skickat dataa
    private Integer timeout;   // för att vänta på svar från servern (i ms)
    private Integer limit;     // bytes

    // Konstruktor som sätter värdena för shutdown, timeout och limit
    public TCPClient(boolean shutdown, Integer timeout, Integer limit) {
        this.shutdown = shutdown;
        this.timeout = timeout;
        this.limit = limit;
    }

    //  för att kommunicera med en server via TCP
    public byte[] askServer(String hostname, int port, byte[] toServerBytes) throws IOException {
        Socket socket = new Socket(hostname, port);

        // sätt den på socketen så att läsning inte väntar för länge
                if (timeout != null) {
                    socket.setSoTimeout(timeout);
        }

        // Skapar en output stream för att skicka data till servern
        OutputStream out = socket.getOutputStream();
        if (toServerBytes != null && toServerBytes.length > 0) { // Kontrollerar att det finns data att skicka
            out.write(toServerBytes); // Skickar data
            out.flush(); // Se till att all data skickas direkt
        }

        // Om shutdown är sant, stäng skrivriktningen på socketen (men låter läsning vara öppen)
        if (shutdown) {
            socket.shutdownOutput();
        }

        // Skapar en input stream för att läsa data från servern
        InputStream in = socket.getInputStream();
        ByteArrayOutputStream responseBuffer = new ByteArrayOutputStream(); //  för att lägga svaret från servern
        byte[] buffer = new byte[512]; // temperoray buffer för att läsa in data
        int bytesRead; // Antal bytes 
        int totalBytesRead = 0; // hur mkt data vi har läst in

        try {
            // Läser data från servern tills anslutningen stängs eller timeout inträffar
            while ((bytesRead = in.read(buffer)) != -1) {
                // Kontrollerar om vi har nått vår maximala gräns
                if (limit != null && totalBytesRead + bytesRead > limit) {
                    responseBuffer.write(buffer, 0, limit - totalBytesRead); // Läser bara till limit
                    break; // Avsluta 
                }
                responseBuffer.write(buffer, 0, bytesRead); // Spara mbytes i buffer
                totalBytesRead += bytesRead; // Uppdaterar totala mängden
            }
        } catch (SocketTimeoutException e) {
            // Om en timeout inträffar, avsluta läsningen och returnera data vi har fått
        } finally {

        // Stäng socketen
        socket.close();
        }
        // Returnera 
        return responseBuffer.toByteArray();
    }
    public byte[] askServer(String hostname, int port) throws IOException {
        return askServer(hostname, port, new byte[0]);
    }
}