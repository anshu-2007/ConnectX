import express from "express";
import { searchUsers } from "../controllers/userController.js";
import authMiddleware from "../middleware/authMiddleware.js";
const router = express.Router();
router.use(authMiddleware);
router.get("/search", searchUsers);
export default router;
