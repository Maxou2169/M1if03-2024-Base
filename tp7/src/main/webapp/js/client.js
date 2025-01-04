/**
 * Fonction spécifiques au métier de l'application.
 * À compléter en vous inspirant de ce qui est déjà fait.
 * La partie ("region") Modèle fait des transformations de données entre les objets de l'application et les contenus des requêtes/réponses.
 * La region Requêtes asynchrones envoie les requêtes au serveur et traite les réponses.
 * @Author Lionel Médini
 */

//#region Modèle
/**
 * Génère un objet correspondant à une requête de création de réservation.
 * @returns {{courtId, creatorId, startTime: string, endTime: string}} Correspond à un ReservationRequestDto côté serveur
 */
function getReservationRequestDto() {
    // Formatage des dates à partir des données du formulaire
    let start = new Date(document.getElementById("startDate").value);
    start.setHours(Number(document.getElementById("startTime").value.split(":")[0]));
    start.setMinutes(Number(document.getElementById("startTime").value.split(":")[1]));
    const end = new Date(start.setMilliseconds(start.getMilliseconds() + Number(document.getElementById("duration").value) * 60000));

    return {
        courtId: document.getElementById("courtId").value,
        creatorId: localUser.login,
        startTime: start.toISOString(),
        endTime: end.toISOString()
    };
}

/**
 * Renvoie le résumé d'une réservation prêt à être templaté dans les vues de type liste
 * @param reservationResponse Le résultat de la promesse "response.json()" après récupération d'une réservation
 * @param resaId L'ID de la réservation (qui n'est pas dans le JSON de la réponse)
 * @returns {{resaId: *, courtId: *, ownerId, startDate: *, startTime}} Le résumé de la réservation
 */
function getReservationResume(reservationResponse, resaId) {

    const result = {
        resaId: resaId.replace("reservations/", "reservation/"),
        courtId: reservationResponse.courtId,
        ownerId: reservationResponse.ownerId,
        startDate: getFormattedDate(new Date(reservationResponse.startTime)),
        startTime: getFormattedTime(new Date(reservationResponse.startTime))
    };

    return result;
}

/**
 * Renvoie le résumé d'une réservation prêt à être templaté dans les vues de type liste
 * @param reservationResponse Le résultat de la promesse "response.json()" après récupération d'une réservation
 * @param resaId L'ID de la réservation (qui n'est pas dans le JSON de la réponse)
 * @returns {{resaId: *, courtId: *, ownerId, startDate: *, startTime}} Le résumé de la réservation
 */
function getReservationAsOwner(reservationResponse) {
    // Process if it's a subscribe or an unsubscribe
    const subscribeUnsubscribe = 
        reservationResponse.players.map(linkDto => linkDto.link).includes(localUser.login) ?
        "Se désinscrire" :
        "S'inscrire";
        
    return {
        ...reservationResponse,
        //resaId: resaId.replace("reservations/", "reservation/"),
        courtId: reservationResponse.courtId,
        ownerId: reservationResponse.ownerId,
        startDate: reservationResponse.startTime.split("T")[0],
        startTime: getFormattedTime(new Date(reservationResponse.startTime)),
        endTime: getFormattedTime(new Date(new Date(reservationResponse.endTime) - new Date(reservationResponse.startTime))),
        subscribeUnsubscribe
    };
}
//#endregion Modèle

//#region Requêtes asynchrones
/**
 * Met à jour le nombre d'utilisateurs de l'API sur la vue "index".
 */
function loadUserCount() {
    sendRequest("/users", "GET", null, false)
        .then((response) => {
            if(response.ok && response.headers.get("Content-Type").includes("application/json")) {
                return response.json();
            } else {
                throw new Error("Response is error (" + response.status + ") or does not contain JSON (" + response.headers.get("Content-Type") + ").");
            }
        }).then((json) => {
        if(Array.isArray(json.users)) {
            document.getElementById("nbUsers").innerText = json.users.length;
        } else {
            throw new Error(json.users + " is not an array.");
        }
    }).catch((err) => {
        console.error("In loadUserCount: " + err);
    });

    if (!localUser)
        return; // In case the user is not logged in for the moment
    else {
        document.getElementById("userName").innerText = localUser.name;
        document.getElementById("ownedReservations").innerText = localUser.ownedReservations.length;
        document.getElementById("registeredReservations").innerText = localUser.registeredReservations.length;
    }

    /*sendRequest(`/users/${localUser.login}`, "GET", null, true)
        .then((response) => {
            if(response.ok && response.headers.get("Content-Type").includes("application/json")) {
                return response.json();
            } else {
                throw new Error("Response is error (" + response.status + ") or does not contain JSON (" + response.headers.get("Content-Type") + ").");
            }
        }).then((json) => {
        if(Array.isArray(json.ownedReservations)) {
            console.log("In loadUserCount:", json.ownedReservations);
            document.getElementById("userName").innerText = localUser.name;
            document.getElementById("ownedReservations").innerText = json.ownedReservations.length;
            document.getElementById("registeredReservations").innerText = json.registeredReservations.length;

        } else {
            throw new Error(json.users + " is not an array.");
        }
    }).catch((err) => {
        console.error("In loadUserCount: " + err);
    });*/
}

/**
 * Charge un utilisateur et template la vue "user" avec cet utilisateur.
 * @param login Le login de l'utilisateur à afficher ou null/undefined pour afficher l'utilisateur logué
 */
async function loadUser(login) {
    if(login) {
        sendRequest("/users/" + login, "GET")
            .then((response) => {
                if (response.ok && response.headers.get("Content-Type").includes("application/json")) {
                    response.json().then(async (user) => {
                        newOwnedReservations = [];
                        if(user.ownedReservations!= null) {
                            for (const resa of user.ownedReservations) {
                                const resaId = extractIdFromLink(resa.link);
                                const reservationDetails = await getReservationDetails(resaId);
                                newOwnedReservations.push(reservationDetails, resaId);
                            }
                            user.ownedReservations = newOwnedReservations;
                        }
                        
                        newRegisteredReservations = [];
                        if(user.registeredReservations!= null) {
                            for (const resa of user.registeredReservations) {
                                const resaId = extractIdFromLink(resa.link);
                                const reservationDetails = await getReservationDetails(resaId);
                                newRegisteredReservations.push(reservationDetails, resaId);
                            }
                            user.registeredReservations = newRegisteredReservations;
                        }
                            templateUser(user);
                    });
                } else {
                    throw new Error("Bad response code (" + response.status + ").");
                }
            })
            .catch((err) => {
                displayRequestResult("Erreur de récupération de l'utilisateur " + login, "alert-danger");
                console.error("In loadUser: " + err);
            });
    } else {
        localUser.ownedReservations = await getOwnedReservations(localUser);
        newOwnedReservations = [];
        if(localUser.ownedReservations!= null) {
            for (const resa of localUser.ownedReservations) {
                const resaId = extractIdFromLink(resa.link);
                const reservationDetails = await getReservationDetails(resaId);
                newOwnedReservations.push(reservationDetails, resaId);
            }
            localUser.ownedReservations = newOwnedReservations;
        }

        localUser.registeredReservations = await getRegisteredReservations(localUser);
        newRegisteredReservations = [];
        if(localUser.registeredReservations!= null) {
            for (const resa of localUser.registeredReservations) {
                const resaId = extractIdFromLink(resa.link);
                const reservationDetails = await getReservationDetails(resaId);
                newRegisteredReservations.push(reservationDetails, resaId);
            }
            localUser.registeredReservations = newRegisteredReservations;
        }
        templateUser(localUser);
    }
}

function getOwnedReservations(user) {
    return sendRequest("/users/" + user.login + "/ownedReservations", "GET")
        .then((response) => {
            if (response.ok && response.headers.get("Content-Type").includes("application/json")) {
                return response.json().then((data) => {
                    return data.ownedReservations;
                });
            } else {
                throw new Error("Bad response code (" + response.status + ").");
            }
        })
        .catch((err) => {
            console.error("Error in getOwnedReservations:", err);
            throw err;
        });
}

function getRegisteredReservations(user) {
    return sendRequest("/users/" + user.login + "/registeredReservations", "GET")
        .then((response) => {
            if (response.ok && response.headers.get("Content-Type").includes("application/json")) {
                return response.json().then((data) => {
                    return data.registeredReservations;
                });
            } else {
                throw new Error("Bad response code (" + response.status + ").");
            }
        })
        .catch((err) => {
            console.error("Error in getRegisteredReservations:", err);
            throw err;
        });
}

function getReservationDetails(reservationId) {
    return new Promise((resolve, reject) => {
        sendRequest("/reservations/" + reservationId, "GET")
            .then((response) => {
                if (response.ok || response.status === 304) {
                    response.json().then((reservation) => {
                        const res = getReservationResume(reservation, reservationId);
                        resolve(res);
                    });
                } else {
                    reject(new Error("Bad response code (" + response.status + ")."));
                }
            })
            .catch((err) => {
                displayRequestResult("Erreur de récupération de la réservation " + reservationId, "alert-danger");
                console.error("In loadReservation: " + err);
                reject(err);
            });
    });
}


function extractIdFromLink(link) {
    return link.split('/').pop();
}

/**
 * Charge la liste de réservations et template la vue "reservationList" avec cette liste.
 */
function loadReservationList() {
    function getReservationLink() {
        fetch('http://localhost:8080/reservations/0', {
            method: 'GET',
          })
            .then(response => {
              if (response.ok) {
                console.log('Réponse reçue !');
                return response.json();
              } else if (response.status === 410) {
                throw new Error('La ressource a été supprimée (410 Gone)');
              } else {
                throw new Error(`Erreur: ${response.status}`);
              }
            })
            .catch(error => {
              console.error('Erreur lors de la requête :', error);
            });
          
    }
    getReservationLink();

    sendRequest("/reservations", "GET")
        .then((response) => {
            if (response.ok && response.headers.get("Content-Type").includes("application/json")) {
                response.json().then((responseBody) => {
                    if (!responseBody.reservations)
                        responseBody.reservations = []
                    Promise.all(responseBody.reservations.map((reservationLink) => {
                        return sendRequest("/" + reservationLink.link, "GET")
                            .then((response) => {
                                if(response.ok || response.status === 304) {
                                    return response.json().then((reservation) => {
                                        return getReservationResume(reservation, reservationLink.link);
                                    });
                                }
                            })
                            .catch((err) => {
                                console.error("In loadReservationList: " + err);
                            });
                    }))
                        .then((reservationResumes) => {
//                            console.log("In loadReservationList:", reservationResumes);
                            templateReservations({resumes: reservationResumes});
                        });
                });
            } else {
                throw new Error("Bad response code (" + response.status + ").");
            }
        })
        .catch((err) => {
            displayRequestResult("Erreur de récupération de la liste de réservations.", "alert-danger");
            console.error("In loadReservationList: " + err);
        });
}

/**
 * 
 * @param {int} resaId The reservation id 
 */
function handleCommentPost() {
    const resaId = window.location.href.split("/").at(-1)
    const commentContentTextArea = document.querySelector("#commentTextArea");
    const content = commentContentTextArea.value;

    sendRequest(`/reservations/${resaId}/comment`, "POST", {content}, true)
    .then((res) => {
        loadReservation(resaId);
    });
}

function handleUpdateReservation() {
    const resaId = window.location.href.split("/").at(-1)

    const startDateTime = new Date(document.querySelector("#reservationStartDateInput").value + "T" + document.querySelector("#reservationStartTimeInput").value);
    const endDateTime = new Date(document.querySelector("#reservationStartDateInput").value + "T" + document.querySelector("#reservationEndTimeInput").value);
    const toSend = {
        courtId: document.querySelector("#court_update_input").textContent,
        startTime : startDateTime.toISOString(),
        endTime : endDateTime.toISOString()
    }
    console.debug(toSend);

    sendRequest(`/reservations/${resaId}`, "PUT", toSend, true)
    .then((res) => {
        loadReservation(resaId);
    });

}

function handleSubscribeUnsub() {
    const resaId = window.location.href.split("/").at(-1)

    sendRequest(`/reservations/${resaId}`, "GET", null, true) 
    .then((res) => {
        res.json().then((resaDto) => {

            const alreadySubscribed = 
                resaDto.players.map(linkDto => linkDto.link).includes(localUser.login);
            const subscribeUnsubscribe = alreadySubscribed ? "unregister" :
                "register";
            const method = alreadySubscribed ? "DELETE" : "POST";
            sendRequest(`/reservations/${resaId}/${subscribeUnsubscribe}`, method, {}, true)
            .then((__) => {
                loadReservation(resaId);
            });
        })

    })


}

function handleDeleteReservation() {
    console.debug("Deletion called");
    const resaId = window.location.href.split("/").at(-1)
    sendRequest(`/reservations/${resaId}`, "DELETE", null, true)
    .then((res) => {
        loadReservationList();
    });
}

/**
 * Charge une réservation et template la vue "reservation" avec cette réservation.
 * @param resaId L'ID de la réservation à templater
 */
function loadReservation(resaId) {
    sendRequest("/reservations/" + resaId, "GET")
        .then((response) => {
            if (response.ok && response.headers.get("Content-Type").includes("application/json")) {
                response.json().then((reservation) => {
//                    console.log("In loadReservation:", reservation);
                    templateReservation(getReservationAsOwner(reservation));
                });
            } else {
                throw new Error("Bad response code (" + response.status + ").");
            }
        })
        .catch((err) => {
            displayRequestResult("Erreur de récupération de la réservation " + resaId, "alert-danger");
            console.error("In loadReservation: " + err);
        });
}

/**
 * Crée une nouvelle réservation à partir des données dans le formulaire de la page.
 */
function createReservation() {
    // Récupération des données correctement formatées
    const body = getReservationRequestDto();
//    console.log("In createReservation:", body);

    // Envoi de la requête
    sendRequest("/reservations", "POST", body)
        .then((response) => {
            if(response.status === 201 && response.headers.get("Location").includes("reservations/")) {
                const resaId = response.headers.get("Location").split("reservations/")[1];
                displayRequestResult("Réservation créée", "alert-success");
                token = response.headers.get("Authorization").substring(7);
                location.hash = "#reservation/" + resaId;
            } else {
                throw new Error("Bad response code (" + response.status + ") or missing header.");
            }
        })
        .catch((err) => {
            displayRequestResult("Création de la réservation refusée ou impossible", "alert-danger");
            console.error("In createReservation: " + err);
        })
}

/**
 * Envoie la requête de login en fonction du contenu des champs de l'interface.
 */
function connect() {
    const body = {
        login: document.getElementById("login_input").value,
        name: document.getElementById("name_input").value
    };
    sendRequest("/users/login", "POST", body)
        .then((response) => {
            if(response.status === 204) {
                displayRequestResult("Connexion réussie", "alert-success");
                token = response.headers.get("Authorization").substring(7);
                console.log("In login: Authorization = " + token);
                location.hash = "#index";
                sendRequest("/users/" + body.login, "GET")
                    .then((response) => {
                        response.json().then(async (user) => {
                            localUser = user;
                            localUser.ownedReservations = await getOwnedReservations(localUser);
                            localUser.registeredReservations = await getRegisteredReservations(localUser);
                            templateHeader(user);
                            displayConnected(true);
                            console.log("Login\nlocalUser :" + JSON.stringify(localUser));
                        });
                    });
            } else {
                throw new Error("Bad response code (" + response.status + ").");
            }
        })
        .catch((err) => {
            displayRequestResult("Connexion refusée ou impossible", "alert-danger");
            console.error("In login: " + err);
        })
}

/**
 * Réalise la déconnexion.
 */
function deco() {
    sendRequest("/users/logout", "POST")
        .then((response) => {
            if(response.status === 204) {
                displayRequestResult("Déconnexion réussie", "alert-success");
                token = null;
                delete(localUser);
                console.log("Logout\nlocalUser :" + JSON.stringify(localUser));
                location.hash = "#index";
            } else {
                throw new Error("Bad response code (" + response.status + ").");
            }
        })
        .catch((err) => {
            displayRequestResult("Déconnexion refusée ou impossible", "alert-danger");
            console.error("In logout: " + err);
        })

    location.hash = "#index";
    displayConnected(false);
}

/**
 * Convenience function qui génère et envoie la requête de la "bonne" façon pour l'application.
 * @param path Le chemin sur le serveur à partir de l'URL de base
 * @param method La méthode HTTP
 * @param body Un objet JS sérialisable en JSON ou null
 * @param auth Un booléen qui indique si un token doit être envoyé (si utilisateur connecté)
 * @returns {Promise<Response>} La promesse renvoyée par fetch après l'envoi de la requête
 */
function sendRequest(path, method, body = null, auth = true) {
    let requestConfig = {
        method: method,
        headers: new Headers(),
        mode: "cors" // pour le cas où vous utilisez un serveur différent pour l'API et le client.
    };

    if(body != null) {
        requestConfig.headers.append("Content-Type", "application/json");
        requestConfig.body = JSON.stringify(body);
    } else {
        requestConfig.headers.append("Accept", "application/json");
    }
    if(auth && token != null) {
        requestConfig.headers.append("Authorization", "Bearer " + token);
    }

    return fetch(baseUrl + path, requestConfig);
}

/**
 * Mise à jour de la page d'accueil
 */
setInterval(loadUserCount, 5000);
//#endregion Requêtes asynchrones
