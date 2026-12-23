import userRoutes from './routes/userRoutes.js';
import chatRoutes from './routes/chatRoutes.js';
import express from "express";
import cors from "cors";
import helmet from "helmet";
import rateLimit from "express-rate-limit";
import authRoutes from "./routes/authRoutes.js";
const app = express();
app.use(helmet());
app.use(cors());
app.use(express.json({ limit: "10kb" }));
const limiter = rateLimit({
    windowMs: 15 * 60 * 1000,
    limit: 100
});
app.use("/api", limiter);
app.get("/", (req, res) => {
    res.json({
        success: true,
        message: "Welcome to ConnectX API"
    });
});
app.get("/api/health", (req, res) => {
    res.json({
        success: true,
        status: "Server is running",
        application: "ConnectX"
    });
});
app.use("/api/auth", authRoutes);
app.use("/api/chat", chatRoutes);
app.use("/api/users", userRoutes);
export default app;
