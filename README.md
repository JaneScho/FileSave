# FileSave
### A locally hosted File Server
*Developed by Chantal Westenberg and Jannes Schophuis*
 - -- 
This Project was developed in the university class "Software 
Architektur" at the Hochschule Osnabrück.<br>

The aim of the software is to provide a simple, self-hosted file 
server where users can upload files to either one of two private 
storage locations, or share them in a public folder, visible to 
all other users. The available upload locations are:

| Location | Description                                                                                                   | 
|----------|---------------------------------------------------------------------------------------------------------------|
| files    | a private folder, only accessible by the owner. Can hold all kinds of files and can be organized with folders |
| gallery  | a private folder, only for the upload of images. All images are in the same folder                            |
| shared   | a public folder. Acts like the "files"-folder, but public for all.                                            |

An additional feature is the API, that enables a User to use the 
stored files in various other ways. Be it a simple download via 
curl or using the image-storage to provide Images for their own 
developed application as to not have them baked into the source code.

### Login information
The Software uses Keycloak for authentication. To Access the 
integrated UI, use one of the following logins:

| User    | Password   |
|---------|------------|
| chantal | chantalSWA |
| jannes  | jannesSWA  |
| admin   | adminSWA   |

At the moment there is no Endpoint to dynamically add or change Users.

 - --

This Project uses the Quarkus Framework