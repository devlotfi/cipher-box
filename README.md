<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/github-banner.png">

# 📜 esp-now-mqtt-gateway

A secure E2E encrypted communication and isolated communication infrastructure

# 📌 Contents

- [Tech stack](#tech-stack)
- [Concept](#concept)
- [Architecture](#architecture)
- [Encryption At Rest](#encryption-at-rest)
- [Chat Encryption](#chat-encryption)
- [Mobile Apps](#mobile-apps)

# Tech stack

## App

<p float="left">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/jetpack-compose.svg">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/compose-query.svg">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/compose-vstore.svg">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/compose-form.svg">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/kanyon.svg">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/tinyproto.svg">
</p>

## Services

<p float="left">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/mqtt.svg">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/tor.svg">
</p>

## Embedded

<p float="left">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/cpp.svg">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/arduino.svg">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/espressif.svg">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/tinyproto.svg">
</p>

## Diagrams

<p float="left">
  <img height="50px" src="https://devlotfi.github.io/stack-icons/icons/drawio.svg">
</p>

# Concept

Modern cryptographic algorithms, including Post-Quantum Cryptography (PQC) and AES, can provide extremely strong security. However, the client device handling unencrypted data remains a major attack surface.

Closed-source firmware, background processes, operating system vulnerabilities, and exposed I/O interfaces (Wi-Fi, Bluetooth, USB), combined with integrated sensors (GPS, microphone, camera), can introduce vulnerabilities that allow attackers to access sensitive data before encryption or after decryption, effectively bypassing communication encryption.

## Project Objectives

The goal is to develop a highly isolated and secure communication setup that minimizes the device's attack surface and protects sensitive data through multiple layers of security.

The project aims to:

- **Isolated environment:** Restrict the environment in which plaintext data is handled and minimize access from untrusted processes.
- **Controlled I/O:** Allow external communication only through strictly controlled interfaces.
- **Custom encrypted chat protocol:** Design a secure communication protocol using modern cryptographic primitives, including post-quantum cryptography.
- **Secure P2P architecture:** Implement peer-to-peer communication using secure transport, minimizing reliance on centralized infrastructure while protecting data in transit.
- **Encryption at rest:** Encrypt locally stored messages, files, credentials, and other sensitive data.
- **Duress PIN:** Implement a duress PIN that triggers a secure data-wiping mechanism when entered.
- **Hardware security:** Disable or physically remove unnecessary sensors and hardware components.
- **Software hardening:** Minimize reliance on closed-source software, firmware, and unnecessary background services.
- **Hiding The Apps:** Hide the app behind a calculator app and access the real app using a defined pin.

The solution should provide strong security independently of GrapheneOS, avoiding mandatory dependencies on specific phone models, hardware requirements, or the limited availability of supported devices.

GrapheneOS would remain an optional security enhancement for compatible devices, providing additional OS-level protections when available.

**The ultimate objective is to secure not only the communication channel, but also the device, stored data, and environment in which plaintext information exists.**

# Architecture

## General Architecture

- For our system we have 2 device setup, the isolated client and the gateway. we suppose each user has the this
- The isolated client is the only place where plaintext is handeled and this devices only has 1 IO interface wich is the serial link with an esp32
- The esp32 only handles relaying bytestreams between the isolated client (USB Serial) and the gateway (Bluetooth)
- To ensure reliable and high-speed data transfer we use 2 Tinyproto peers as a reliability layer that handles full-duplex bytestreams between client and gatway
- The gateway is in charge of sending and receiving data on the chosen method, it hosts a ktor HTTP seriver as an onion service and connects to an MQTT broker
- The use of a proper VPN is also advised while not mandatory
- We use 2 transports because tor is sometimes unstable in cases where mobility and IP changes are involved so MQTT takes on as a reliable solution while tor is a backup when MQTT broker is compromised

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-architecture.png">

## Serial Data Transfer

- Serial data transfer relies on Tinyproto for reliability, but its only handles transferring fixed size frames
- We create our own layer on top of it that takes the full data to transfer and splits it into numbered frames to be handeled by Tinyproto
- After sending frames the receiver reassembeled the frames to make the full data

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-serial.png">

## Addressing

- In this system each user is identified by 2 identifiers which allow communication between users
- The address of the hosted onion service on the gateway
- An MQTT topic always subscribed to by the user gateway

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-addressing.png">

## Sending

- Each send message goes through a chosed method of transport (TOR or MQTT)
- The client expects and ACK from the gateway to mark the message as delivered
- If sent with TOR the message is considered delivered if we make a successful HTTP request to the recipients onion service
- If sent with MQTT the message is considered delivered if the recipients gateway sends back and ACK message
- Sending messages follows a (Fire and forget) scheme without retries, In case of failure or unreachability retrying is handled by the user

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-sending.png">

## Receiving

- Reception is handled by a queue and inbox system
- When the gateway receives a message, it persists it by storing it in a queue
- The gateway will try to forward the each message to the client and expect and ACK and retries in case of failure or disconnection
- When the client receives a messages it stores the encrypted message in a plaintext DB handeled by the long running service
- The messages are only decrypted after or when the user authenthicates into the app and unlocks the keys

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-receiving.png">

# Encryption at rest

## Storage setup

- To setup encryption at rest the user gives 2 pins the access pin and the duress pin which wipes the app data and keys without a warning
- We generate a random password for the encrypted DB and encrypt them with an AES keys from Android Keystore and a derived key from the user pin using Argon2ID to protect low entropy secrets

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-storage-setup.png">

## Storage access

- To access the encrypted DB the user inputs the pin which drives the AES key and in combination with the Android Keystore AES keys we can decrypt the DB password
- If the user gives the duress pin, app data is wiped

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-storage-access.png">

# Chat Encryption

- In our system we designed an encrypted communication protocol called SKR (Simple Key Ratchet)
- The goal is to ensure E2E encryption and forward-secrecy
- In our system each user has global long lives keys and keys related to a specific contact
- The user has global ML-KEM and ML-DSA keys for encryption and signature
- For each contact we also have 2 sets Inbound of ML-KEM keys (current and next) used for receiving from that contact
- We also store Outbound ML-KEM Public keys used to send to that contact
- A message is encrypted with both contact specific keys for the main encyption and global keys for hiding metadata
- Contact specific keys have a sequence number defined by the receiver (owner of private keys of those keys)
- When sending a message we always include the next public keys which the recipient will use later to contact the sender
- When receiving a message we check which keys of which sequence number has been used to encrypt the message
- If its the current the user havnt received the next key yet, but if its the next that is a proof that the user has received the next keypair, so we discard current and next becomes current and we generate a new keypair for next and sequence number is incremented
- This procedure is done by both parties of the conversation 

## User Keys

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-keys.png">

## Encryption Procedure

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-encryption.png">

## Decryption Procedure

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-decryption.png">

## Chat Encryption Example

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-chat.png">

# Mobile Apps

## Login Screens

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-1.png">

## Calculator Camouflage

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-2.png">

## Gateway App

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-3.png">
<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-4.png">

## Client App

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-5.png">
<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-6.png">
<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-7.png">
<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-8.png">
