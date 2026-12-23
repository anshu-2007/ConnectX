import dotenv from "dotenv";
import http from "http";
import { Server } from "socket.io";
import app from "./app.js";
import connectDB from "./config/db.js";
import { configureChatSocket } from "./sockets/chatSocket.js";
dotenv.config();
const PORT = process.env.PORT || 5000;
const startServer = async () => {
    try {
        await connectDB();
        const httpServer = http.createServer(app);
        const io = new Server(httpServer, {
            cors: {
                origin: "*",
                methods: ["GET", "POST"]
            }
        });
        configureChatSocket(io);
        httpServer.listen(PORT, "0.0.0.0", () => {
            console.log("--------------------------------");
            console.log("       CONNECTX BACKEND          ");
            console.log("--------------------------------");
            console.log(`Server running on port ${PORT}`);
            console.log(`Local URL: http://localhost:${PORT}`);
            console.log("Socket.IO: Enabled");
            console.log("Database: Connected");
            console.log("--------------------------------");
        });
    } catch (error) {
        console.error("Server startup failed:", error.message);
        process.exit(1);
    }
};
startServer();
