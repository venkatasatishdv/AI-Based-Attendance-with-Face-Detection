import { FaceDetector, FilesetResolver } from
    "https://cdn.jsdelivr.net/npm/@mediapipe/tasks-vision@0.10.14";

const video = document.getElementById("camera");
const placeholder = document.getElementById("cameraPlaceholder");
const startButton = document.getElementById("startCamera");
const stopButton = document.getElementById("stopCamera");
const submitButton = document.getElementById("markAttendance");
const statusBadge = document.getElementById("faceStatus");
const detectionText = document.getElementById("detectionText");
const form = document.getElementById("attendanceForm");
const message = document.getElementById("message");

let stream = null;
let detector = null;
let detectionLoop = null;
let faceIsDetected = false;
let lastVideoTime = -1;

function showMessage(text, kind = "") {
    message.textContent = text;
    message.className = `message ${kind}`;
}

async function loadDetector() {
    const vision = await FilesetResolver.forVisionTasks(
        "https://cdn.jsdelivr.net/npm/@mediapipe/tasks-vision@0.10.14/wasm"
    );
    detector = await FaceDetector.createFromOptions(vision, {
        baseOptions: {
            modelAssetPath:
                "https://storage.googleapis.com/mediapipe-models/face_detector/blaze_face_short_range/float16/1/blaze_face_short_range.tflite",
            delegate: "CPU"
        },
        runningMode: "VIDEO",
        minDetectionConfidence: 0.6
    });
}

function setFaceState(detected) {
    faceIsDetected = detected;
    submitButton.disabled = !detected;
    statusBadge.textContent = detected ? "Face detected" : "Face not detected";
    detectionText.textContent = detected
        ? "A face is visible. You can submit attendance."
        : "Keep your face visible in the camera.";
    statusBadge.style.background = detected
        ? "rgba(22,128,74,.9)" : "rgba(15,23,42,.82)";
}

function detectFrame() {
    if (!detector || video.readyState < 2) {
        detectionLoop = requestAnimationFrame(detectFrame);
        return;
    }

    if (video.currentTime !== lastVideoTime) {
        lastVideoTime = video.currentTime;
        try {
            const result = detector.detectForVideo(video, performance.now());
            setFaceState(Boolean(result.detections && result.detections.length));
        } catch (error) {
            console.error("Face detection error:", error);
            setFaceState(false);
        }
    }
    detectionLoop = requestAnimationFrame(detectFrame);
}

async function startCamera() {
    showMessage("");
    try {
        if (!navigator.mediaDevices?.getUserMedia) {
            throw new Error("Camera access is unavailable. Use localhost or HTTPS in a supported browser.");
        }
        startButton.disabled = true;
        detectionText.textContent = "Loading face detection model...";
        if (!detector) await loadDetector();

        stream = await navigator.mediaDevices.getUserMedia({
            video: { facingMode: "user" },
            audio: false
        });
        video.srcObject = stream;
        await video.play();

        placeholder.hidden = true;
        stopButton.disabled = false;
        startButton.disabled = true;
        setFaceState(false);
        detectFrame();
    } catch (error) {
        console.error(error);
        showMessage(error.message || "Unable to start the camera.", "error");
        startButton.disabled = false;
        detectionText.textContent = "Camera could not be started.";
    }
}

function stopCamera() {
    if (detectionLoop) cancelAnimationFrame(detectionLoop);
    detectionLoop = null;
    if (stream) stream.getTracks().forEach(track => track.stop());
    stream = null;
    video.srcObject = null;
    placeholder.hidden = false;
    startButton.disabled = false;
    stopButton.disabled = true;
    setFaceState(false);
    detectionText.textContent = "Start the camera to begin.";
}

startButton.addEventListener("click", startCamera);
stopButton.addEventListener("click", stopCamera);

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!faceIsDetected) {
        showMessage("A face must be detected before marking attendance.", "error");
        return;
    }

    const studentId = document.getElementById("studentId").value.trim();
    const studentName = document.getElementById("studentName").value.trim();
    if (!studentId || !studentName) {
        showMessage("Enter both student ID and student name.", "error");
        return;
    }

    submitButton.disabled = true;
    showMessage("Submitting attendance...");
    try {
        const body = new URLSearchParams({
            studentId,
            studentName,
            faceDetected: "true"
        });
        const response = await fetch("api/attendance", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
            body
        });
        const result = await response.json();
        if (!response.ok || !result.success) {
            throw new Error(result.message || "Attendance could not be marked.");
        }
        showMessage(`Attendance marked for ${result.studentId} at ${result.time}.`, "success");
    } catch (error) {
        showMessage(error.message || "Server connection failed.", "error");
    } finally {
        submitButton.disabled = !faceIsDetected;
    }
});

window.addEventListener("beforeunload", stopCamera);
