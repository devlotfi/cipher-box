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

## Overview

Each user has two devices: an **isolated client** and a **gateway**. Only the isolated client ever handles plaintext.

| Component | Role | Sees plaintext? |
|---|---|---|
| **Isolated client** | Runs the chat app, holds all keys, encrypts and decrypts. Its only I/O interface is a USB serial link to the ESP32. | Yes |
| **ESP32 bridge** | Relays raw byte streams between the client (USB serial) and the gateway (Bluetooth). It does not parse or store anything. | No |
| **Gateway** | Sends and receives packets over the network. Hosts a Ktor HTTP server as a Tor onion service and connects to an MQTT broker. | No (ciphertext only) |

Design points:

- **Reduced attack surface:** the client has no Wi-Fi, mobile data, Bluetooth or other network path. Everything that touches the network lives on the gateway.
- **Reliable link:** two Tinyproto peers provide a reliable, full-duplex byte stream between the client and the gateway.
- **Two transports:** MQTT is the reliable default, since Tor can be unstable when the user is moving or the IP changes. Tor is the backup if the MQTT broker is unavailable or compromised.
- **VPN:** using a proper VPN on the gateway is recommended but not required.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-architecture.png">

## Serial Data Transfer

Tinyproto gives us reliable delivery, but only for fixed-size frames. We add our own layer on top of it:

1. The sender takes the complete payload and splits it into **numbered frames**.
2. Tinyproto delivers each frame reliably and in order.
3. The receiver **reassembles** the frames by number into the original payload.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-serial.png">

## Addressing

Each user is reachable through two identifiers:

- **Onion address:** the address of the onion service hosted on their gateway (used for Tor).
- **MQTT topic:** a topic their gateway is always subscribed to (used for MQTT).

Contacts are added by registering these addresses together with the contact's public keys.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-addressing.png">

## Sending

The user picks a transport for each message. Sending is **fire and forget**: the system does not retry automatically, and the user decides whether to resend after a failure.

| Transport | The message is marked "delivered" when |
|---|---|
| **Tor** | The gateway makes a successful HTTP request to the recipient's onion service. |
| **MQTT** | The recipient's gateway publishes back an ACK message. |

In both cases, "delivered" means the packet reached the **recipient's gateway**. It does not mean the recipient's client has received it or the user has read it. The client waits for the gateway's ACK before updating the message status.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-sending.png">

## Receiving

Reception uses a queue-and-inbox design so messages survive disconnections:

1. The gateway receives a packet and **persists it in a queue** before anything else.
2. The gateway forwards each queued packet to the client and waits for an ACK. If the client is disconnected or the ACK doesn't arrive, it **retries**.
3. The client stores the packet **still encrypted** in an inbox database. This database is managed by a long-running background service, so it can receive messages while the app is locked.
4. Messages are decrypted only after the user authenticates and unlocks the keys.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-receiving.png">

## Unverified messages

The outer layer is sealed to the user's global key, so anyone who knows the user's public key and address can send a packet. Packets that open but can't be tied to a registered contact are never mixed into normal conversations. They go to a separate **Unverified** section.

| Case | What happened | Shown as |
|---|---|---|
| **Unknown sender** | The sender isn't in the contact list. This includes **one-sided contacts**, where the sender added us but we haven't added them. | Unverified, sender unknown |
| **Outer layer only** | The packet opened, but it has no inner layer, so it carries no signature or contact key. | Unverified, no authentication |
| **Known contact, invalid signature** | The claimed sender is registered, but the signature doesn't match the stored key. This can be a forgery, or the contact changed their keys. | Unverified, **warning: possible impersonation or key change** |

Rules for unverified messages:

- **Everything shown is a claim.** The displayed name or ID comes from the sender, not from a verified key. It is labelled as unverified.
- **They are isolated.** They never appear in a contact's conversation, never update that contact's keys, and never trigger key rotation.
- **Plain text only.** No links, files, images or previews are opened or rendered automatically.
- **No automatic replies.** The app sends no ACK, read receipt, or next key in response.
- **Adding a contact is manual.** The user can add a sender as a contact from the Unverified section. Any keys included in the message are not trusted until the user has compared fingerprints out of band.
- **Bounded storage.** The section has size, count and rate limits, and old items are purged. Its contents are encrypted at rest like everything else and are wiped by the duress PIN.
- **Opt-out.** The user can disable the section, in which case these packets are dropped.

# Encryption at Rest

All locally stored messages, files, credentials and keys are protected by a database password that is never stored in plain form.

## Storage setup

1. The user chooses two PINs: an **access PIN** and a **duress PIN**.
2. The app generates a **random password** for the encrypted database.
3. That password is encrypted using two independent secrets:
   - an AES key held in the **Android Keystore**, and
   - a key derived from the access PIN with **Argon2id**, which slows down guessing of a low-entropy PIN.
4. Only the encrypted password is stored. Both secrets are needed to recover it.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-storage-setup.png">

## Storage access

1. The user enters their PIN.
2. The app derives the PIN key with Argon2id and combines it with the Keystore key to decrypt the database password.
3. The password unlocks the database.

If the user enters the **duress PIN** instead, the app **wipes all app data and keys immediately, with no warning or confirmation**.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-storage-access.png">

# Chat Encryption

Messages are protected by a custom protocol called **SKR (Sealed KEM Ratchet)**. Its goals are end-to-end encryption, forward secrecy, and hiding metadata from the gateway and the network. It is built entirely on post-quantum primitives: ML-KEM for encryption and ML-DSA for signatures.

## Keys

| Key | Scope | Purpose |
|---|---|---|
| **Global ML-KEM key pair** | One per user, long-lived | Outer layer: lets senders seal a packet so only this user can open it. |
| **Global ML-DSA key pair** | One per user, long-lived | Signs every message. |
| **Inbound ML-KEM key pairs (current and next)** | One set per contact | Used to receive from that contact. The user keeps both private keys. |
| **Outbound ML-KEM public key** | One per contact | Used to send to that contact. It is the contact's latest advertised key. |

Each contact-specific key carries a **sequence number**, assigned by the key's owner (the receiver).

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-keys.png">

## Two layers of encryption

Each message is encrypted twice:

1. **Inner layer (content):** the message is encrypted to the contact-specific outbound key, signed with the sender's ML-DSA key, and tagged with the sequence number of the key used. This layer provides confidentiality, authentication and forward secrecy.
2. **Outer layer (metadata):** the signed inner packet is then sealed to the recipient's global ML-KEM key. The sender's identity, the signature and the sequence number are all inside this layer, so the gateway and the network see only an opaque ciphertext.

Both layers use ML-KEM to derive an AES-GCM key for each packet, with a fresh encapsulation every time.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-encryption.png">

## Key rotation

Every message includes the sender's **next public key** (and its sequence number), which the recipient will use for replies.

When a message arrives, the receiver checks which inbound key was used:

- **Current key:** the sender has not yet received our "next" key. Nothing changes.
- **Next key:** this proves the sender received and used our next key. So we **discard the current key, promote next to current, generate a new next key and increment the sequence number**.

Both sides apply the same rule independently. Old private keys are deleted once replaced, which is what gives the protocol forward secrecy.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-decryption.png">

## Example

Alice and Bob each start with a current inbound key (sequence 0), a next inbound key (sequence 1), and the other's sequence-0 public key.

1. Alice sends Bob a message encrypted to his sequence-0 key, attaching her next key (sequence 1).
2. Bob decrypts it with his current key. He records Alice's sequence-1 key as his outbound key for her. No rotation yet, since a current key was used.
3. Bob replies, encrypted to Alice's sequence-1 key, attaching his own next key (sequence 1).
4. Alice decrypts with her **next** key. That proves Bob has her next key, so she promotes it to current, deletes the old current key, and generates a new next key (sequence 2).
5. Bob later does the same when Alice uses his next key.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/diagrams/diagrams-chat.png">

## Status and limitations

- SKR is a **custom design and has not been independently reviewed**. It is inspired by Signal's Sealed Sender and the Double Ratchet, but it does not inherit their security analysis.
- Keys are registered **manually** between users, so the protocol has no built-in protection against a substituted key at setup. Verify keys out of band (for example by comparing fingerprints in person).
- Forward secrecy advances as the keys rotate, which happens when conversation turns alternate. A user who only receives keeps the same inbound key until they send something.
- Messages stay encrypted in the inbox until the user unlocks the app, so the key rotation for those messages happens at unlock time.
- ML-DSA signatures are not deniable. Every message is cryptographic proof of who sent it.
- The Unverified section can receive messages from anyone who knows the user's public key and address. Its content is unauthenticated and may be spam or impersonation, and the app does not allow blocking by sender, because the sender identity can be forged.
- A one-sided contact can't be read as a normal message. The sender's message stays unverified until both sides have registered each other.

# Mobile Apps

## Login Screens

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-1.png">

## Calculator Camouflage

The real app is hidden behind a working calculator. Entering the configured PIN opens it.

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-2.png">

## Gateway App

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-3.png">
<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-4.png">

## Client App

<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-5.png">
<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-6.png">
<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-7.png">
<img src="https://raw.githubusercontent.com/devlotfi/cipher-box/master/github-assets/preview/preview-8.png">
