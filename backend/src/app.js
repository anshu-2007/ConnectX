import path from "path";
import express from "express";
import cors from "cors";
import helmet from "helmet";
import { rateLimit } from "express-rate-limit";
import authRoutes from "./routes/authRoutes.js";
import chatRoutes from "./routes/chatRoutes.js";
import userRoutes from "./routes/userRoutes.js";

const app = express();
app.set("trust proxy", 1);

app.use(helmet({
    crossOriginResourcePolicy: { policy: "cross-origin" }
}));
app.use(cors());
app.use(express.json({ limit: "10kb" }));

// Serve uploaded profile pictures statically
const uploadsPath = path.join(process.cwd(), "uploads");
app.use("/uploads", express.static(uploadsPath));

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
