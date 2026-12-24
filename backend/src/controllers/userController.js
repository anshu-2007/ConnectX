import User from "../models/User.js";
import { processAvatarUpload } from "../middleware/uploadMiddleware.js";

export const searchUsers = async (req, res) => {
    try {
        const query = req.query.search?.trim();
        if (!query || query.length < 2) {
            return res.status(200).json({
                success: true,
                users: []
            });
        }
        const users = await User.find({
            _id: { $ne: req.user._id },
            $or: [
                { name: { $regex: query, $options: "i" } },
                { email: { $regex: query, $options: "i" } }
            ]
        })
            .select("name email avatarUrl bio")
            .limit(20);
        return res.status(200).json({
            success: true,
            users
        });
    } catch (error) {
        return res.status(500).json({
            success: false,
            message: "Could not search users",
            error: error.message
        });
    }
};

export const getProfile = async (req, res) => {
    try {
        const user = await User.findById(req.user._id);
        if (!user) {
            return res.status(404).json({
                success: false,
                message: "User not found"
            });
        }
        return res.status(200).json({
            success: true,
            user: {
                id: user._id,
                name: user.name,
                email: user.email,
                avatarUrl: user.avatarUrl,
                bio: user.bio,
                createdAt: user.createdAt
            }
        });
    } catch (error) {
        return res.status(500).json({
            success: false,
            message: "Could not fetch profile",
            error: error.message
        });
    }
};

export const updateProfile = async (req, res) => {
    try {
        const { name, bio } = req.body;
        const updates = {};

        if (name !== undefined) {
            const trimmedName = name.trim();
            if (trimmedName.length < 2 || trimmedName.length > 50) {
                return res.status(400).json({
                    success: false,
                    message: "Name must be between 2 and 50 characters"
                });
            }
            updates.name = trimmedName;
        }

        if (bio !== undefined) {
            const trimmedBio = bio.trim();
            if (trimmedBio.length > 200) {
                return res.status(400).json({
                    success: false,
                    message: "Bio cannot exceed 200 characters"
                });
            }
            updates.bio = trimmedBio;
        }

        const user = await User.findByIdAndUpdate(
            req.user._id,
            { $set: updates },
            { new: true, runValidators: true }
        );

        return res.status(200).json({
            success: true,
            message: "Profile updated successfully",
            user: {
                id: user._id,
                name: user.name,
                email: user.email,
                avatarUrl: user.avatarUrl,
                bio: user.bio,
                createdAt: user.createdAt
            }
        });
    } catch (error) {
        return res.status(500).json({
            success: false,
            message: "Could not update profile",
            error: error.message
        });
    }
};

export const uploadAvatar = async (req, res) => {
    try {
        if (!req.file) {
            return res.status(400).json({
                success: false,
                message: "Please select an image file to upload"
            });
        }

        const avatarUrl = await processAvatarUpload(req, req.file);

        const user = await User.findByIdAndUpdate(
            req.user._id,
            { avatarUrl },
            { new: true }
        );

        return res.status(200).json({
            success: true,
            message: "Profile picture updated successfully",
            user: {
                id: user._id,
                name: user.name,
                email: user.email,
                avatarUrl: user.avatarUrl,
                bio: user.bio,
                createdAt: user.createdAt
            }
        });
    } catch (error) {
        return res.status(500).json({
            success: false,
            message: error.message || "Could not upload profile picture"
        });
    }
};
