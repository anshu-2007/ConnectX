import express from "express";
import { searchUsers, getProfile, updateProfile, uploadAvatar } from "../controllers/userController.js";
import authMiddleware from "../middleware/authMiddleware.js";
import { upload } from "../middleware/uploadMiddleware.js";

const router = express.Router();

router.use(authMiddleware);

router.get("/search", searchUsers);
router.get("/profile", getProfile);
router.put("/profile", updateProfile);
router.post(
    "/avatar",
    (req, res, next) => {
        upload.single("avatar")(req, res, (err) => {
            if (err) {
                return res.status(400).json({
                    success: false,
                    message: err.message || "Error uploading image file"
                });
            }
            next();
        });
    },
    uploadAvatar
);

export default router;
