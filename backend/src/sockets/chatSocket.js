import jwt from "jsonwebtoken";
import mongoose from "mongoose";
import User from "../models/User.js";
import Conversation from "../models/Conversation.js";
import Message from "../models/Message.js";
const onlineUsers = new Map();
export const configureChatSocket = (io) => {
    io.use(async (socket, next) => {
        try {
            const token = socket.handshake.auth?.token;
            if (!token) {
                return next(new Error("Authentication required"));
            }
            const decoded = jwt.verify(token, process.env.JWT_SECRET);
            const user = await User.findById(decoded.userId);
            if (!user) {
                return next(new Error("User not found"));
            }
            socket.user = user;
            next();
        } catch (error) {
            next(new Error("Invalid or expired token"));
        }
    });
    io.on("connection", async (socket) => {
        const userId = socket.user._id.toString();
        if (!onlineUsers.has(userId)) {
            onlineUsers.set(userId, new Set());
        }
        onlineUsers.get(userId).add(socket.id);
        if (onlineUsers.get(userId).size === 1) {
            io.emit("user_status_changed", {
                userId,
                status: "online",
                lastSeen: null
            });
        }
        socket.emit("online_users", Array.from(onlineUsers.keys()));
        console.log(`User connected: ${socket.user.name}`);
        socket.on("get_user_status", async (data, callback) => {
            try {
                const { userId: requestedUserId } = data || {};
                if (!mongoose.Types.ObjectId.isValid(requestedUserId)) {
                    throw new Error("Invalid user ID");
                }
                const user = await User.findById(requestedUserId).select("lastSeen");
                if (!user) {
                    throw new Error("User not found");
                }
                const result = {
                    userId: requestedUserId,
                    status: onlineUsers.has(requestedUserId) ? "online" : "offline",
                    lastSeen: user.lastSeen
                };
                if (typeof callback === "function") callback(result);
            } catch (error) {
                if (typeof callback === "function") {
                    callback({ success: false, message: error.message });
                }
            }
        });
        socket.on("join_conversation", async (data, callback) => {
            try {
                const { conversationId } = data || {};
                if (!mongoose.Types.ObjectId.isValid(conversationId)) {
                    throw new Error("Invalid conversation ID");
                }
                const conversation = await Conversation.findOne({
                    _id: conversationId,
                    participants: socket.user._id
                });
                if (!conversation) {
                    throw new Error("Conversation not found or access denied");
                }
                await socket.join(`conversation:${conversationId}`);
                if (typeof callback === "function") {
                    callback({ success: true, message: "Joined conversation" });
                }
            } catch (error) {
                if (typeof callback === "function") {
                    callback({ success: false, message: error.message });
                }
            }
        });
        socket.on("typing_start", async (data) => {
            try {
                const { conversationId } = data || {};
                if (!mongoose.Types.ObjectId.isValid(conversationId)) {
                    return;
                }
                const conversation = await Conversation.findOne({
                    _id: conversationId,
                    participants: socket.user._id
                });
                if (!conversation) return;
                const room = `conversation:${conversationId}`;
                if (!socket.rooms.has(room)) return;
                socket.to(room).emit("user_typing", {
                    conversationId,
                    userId,
                    userName: socket.user.name,
                    isTyping: true
                });
            } catch (error) {
                console.error("Typing start error:", error.message);
            }
        });
        socket.on("typing_stop", async (data) => {
            try {
                const { conversationId } = data || {};
                if (!mongoose.Types.ObjectId.isValid(conversationId)) {
                    return;
                }
                const conversation = await Conversation.findOne({
                    _id: conversationId,
                    participants: socket.user._id
                });
                if (!conversation) return;
                const room = `conversation:${conversationId}`;
                if (!socket.rooms.has(room)) return;
                socket.to(room).emit("user_typing", {
                    conversationId,
                    userId,
                    userName: socket.user.name,
                    isTyping: false
                });
            } catch (error) {
                console.error("Typing stop error:", error.message);
            }
        });        socket.on("send_message", async (data, callback) => {
            try {
                const { conversationId, text } = data || {};
                if (!mongoose.Types.ObjectId.isValid(conversationId)) {
                    throw new Error("Invalid conversation ID");
                }
                if (typeof text !== "string" || !text.trim()) {
                    throw new Error("Message cannot be empty");
                }
                if (text.trim().length > 5000) {
                    throw new Error("Message is too long");
                }
                const conversation = await Conversation.findOne({
                    _id: conversationId,
                    participants: socket.user._id
                });
                if (!conversation) {
                    throw new Error("Conversation not found or access denied");
                }
                const message = await Message.create({
                    conversation: conversationId,
                    sender: socket.user._id,
                    text: text.trim(),
                    readBy: [socket.user._id]
                });
                conversation.lastMessage = message._id;
                await conversation.save();
                await message.populate("sender", "name email avatarUrl bio");
                const room = `conversation:${conversationId}`;
                await socket.join(room);
                const messageData = message.toObject();
                io.to(room).emit("new_message", messageData);
                if (typeof callback === "function") {
                    callback({
                        success: true,
                        message: "Message sent successfully",
                        data: messageData
                    });
                }
            } catch (error) {
                if (typeof callback === "function") {
                    callback({ success: false, message: error.message });
                }
            }
        });
        socket.on("disconnect", async () => {
            const userSockets = onlineUsers.get(userId);
            if (userSockets) {
                userSockets.delete(socket.id);
                if (userSockets.size === 0) {
                    onlineUsers.delete(userId);
                    const lastSeen = new Date();
                    try {
                        await User.findByIdAndUpdate(userId, { lastSeen });
                    } catch (error) {
                        console.error("Could not update last seen:", error.message);
                    }
                    io.emit("user_status_changed", {
                        userId,
                        status: "offline",
                        lastSeen
                    });
                }
            }
            console.log(`User disconnected: ${socket.user.name}`);
        });
    });
};

