STEP 1 AFTER UNZIP:
1. Rename folder 'github-workflows' -> '.github' then inside it create folder 'workflows' and move build-apk.yml into .github/workflows/build-apk.yml
   OR on GitHub website: Add file > Create new file > type path .github/workflows/build-apk.yml and paste content from github-workflows/build-apk.yml
2. Rename 'gitignore.txt' -> '.gitignore'
3. Rename 'BUILD_WORKFLOW_COPY.yml' is just backup, you can delete it.
WHY? Zip tools hide dot-files (.github) - so I gave you visible names. GitHub Actions ONLY works if file is at .github/workflows/build-apk.yml in repo.
THERE IS NO build/ FOLDER IN SOURCE - it is created by GitHub Actions when it builds. APK comes from Actions > Artifacts.
VERIFY ON GITHUB: you must see .github folder listed. If not, Actions tab will be empty.
